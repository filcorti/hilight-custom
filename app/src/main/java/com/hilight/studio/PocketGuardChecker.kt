package com.hilight.studio

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds

object PocketGuardChecker {

    private const val SENSOR_TIMEOUT_MS = 120L

    private class SampleState(hasAccelSensor: Boolean) {
        @Volatile var isNear: Boolean = false
        @Volatile var accelX: Float = 0f
        @Volatile var accelY: Float = 0f
        @Volatile var accelZ: Float = 9.81f
        val gotProx = AtomicBoolean(false)
        val gotAccel = AtomicBoolean(!hasAccelSensor)
    }

    /**
     * Pure sensor evaluation: returns true when the proximity sensor is covered and the phone is
     * not lying flat on a horizontal surface (e.g. face-down on a desk).
     */
    internal fun evaluatePocketState(
        hasProx: Boolean,
        isNear: Boolean,
        hasAccel: Boolean,
        accelX: Float,
        accelY: Float,
        accelZ: Float,
    ): Boolean {
        if (!hasProx || !isNear) return false
        if (!hasAccel) return true

        val magnitude = sqrt(accelX * accelX + accelY * accelY + accelZ * accelZ)
        val deviationFromGravity = abs(magnitude - 9.81f)
        val tiltX = abs(accelX)
        val tiltY = abs(accelY)

        val isFlatOnTable = tiltX < 2.5f && tiltY < 2.5f && deviationFromGravity < 1.0f
        return !isFlatOnTable
    }

    /**
     * Non-blocking pocket check safe to invoke from Main-dispatcher coroutines.
     */
    suspend fun isInPocketAsync(context: Context): Boolean {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return false
        val proxSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) ?: return false
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val state = SampleState(hasAccelSensor = accelSensor != null)

        val result = withTimeoutOrNull(SENSOR_TIMEOUT_MS.milliseconds) {
            suspendCancellableCoroutine { cont ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        when (event.sensor.type) {
                            Sensor.TYPE_PROXIMITY -> {
                                val maxRange = proxSensor.maximumRange
                                state.isNear = event.values[0] < maxRange && event.values[0] < 5f
                                state.gotProx.set(true)
                            }
                            Sensor.TYPE_ACCELEROMETER -> {
                                state.accelX = event.values[0]
                                state.accelY = event.values[1]
                                state.accelZ = event.values[2]
                                state.gotAccel.set(true)
                            }
                        }
                        if (state.gotProx.get() && state.gotAccel.get() && cont.isActive) {
                            sensorManager.unregisterListener(this)
                            cont.resume(
                                evaluatePocketState(
                                    hasProx = true,
                                    isNear = state.isNear,
                                    hasAccel = accelSensor != null,
                                    accelX = state.accelX,
                                    accelY = state.accelY,
                                    accelZ = state.accelZ,
                                )
                            )
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }

                cont.invokeOnCancellation { sensorManager.unregisterListener(listener) }
                sensorManager.registerListener(listener, proxSensor, SensorManager.SENSOR_DELAY_FASTEST)
                accelSensor?.let {
                    sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_FASTEST)
                }
            }
        }

        return result ?: evaluatePocketState(
            hasProx = state.gotProx.get(),
            isNear = state.isNear,
            hasAccel = accelSensor != null && state.gotAccel.get(),
            accelX = state.accelX,
            accelY = state.accelY,
            accelZ = state.accelZ,
        )
    }

    /**
     * Synchronous pocket check for background/binder threads. Uses a dedicated HandlerThread if
     * accidentally called on the main thread so SensorManager callbacks never deadlock on Main.
     */
    fun isInPocket(context: Context): Boolean {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return false
        val proxSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) ?: return false
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val state = SampleState(hasAccelSensor = accelSensor != null)
        val latch = CountDownLatch(if (accelSensor != null) 2 else 1)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_PROXIMITY -> {
                        val maxRange = proxSensor.maximumRange
                        state.isNear = event.values[0] < maxRange && event.values[0] < 5f
                        if (state.gotProx.compareAndSet(false, true)) {
                            latch.countDown()
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        state.accelX = event.values[0]
                        state.accelY = event.values[1]
                        state.accelZ = event.values[2]
                        if (state.gotAccel.compareAndSet(false, true)) {
                            latch.countDown()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val callbackThread = if (Looper.myLooper() == Looper.getMainLooper()) {
            HandlerThread("pocket-guard-probe").apply { start() }
        } else {
            null
        }
        val callbackHandler = callbackThread?.let { Handler(it.looper) }

        try {
            if (callbackHandler != null) {
                sensorManager.registerListener(listener, proxSensor, SensorManager.SENSOR_DELAY_FASTEST, callbackHandler)
                accelSensor?.let {
                    sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_FASTEST, callbackHandler)
                }
            } else {
                sensorManager.registerListener(listener, proxSensor, SensorManager.SENSOR_DELAY_FASTEST)
                accelSensor?.let {
                    sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_FASTEST)
                }
            }
            latch.await(SENSOR_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        } catch (_: Exception) {
        } finally {
            sensorManager.unregisterListener(listener)
            callbackThread?.quitSafely()
        }

        return evaluatePocketState(
            hasProx = state.gotProx.get(),
            isNear = state.isNear,
            hasAccel = accelSensor != null && state.gotAccel.get(),
            accelX = state.accelX,
            accelY = state.accelY,
            accelZ = state.accelZ,
        )
    }
}
