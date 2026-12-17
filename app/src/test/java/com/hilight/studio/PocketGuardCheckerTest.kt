package com.hilight.studio

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PocketGuardCheckerTest {

    @Test
    fun coveredAndVerticalIsInPocket() {
        assertTrue(
            PocketGuardChecker.evaluatePocketState(
                hasProx = true,
                isNear = true,
                hasAccel = true,
                accelX = 0.2f,
                accelY = 9.7f,
                accelZ = 0.5f,
            )
        )
    }

    @Test
    fun coveredAndFaceDownFlatOnTableIsNotInPocket() {
        assertFalse(
            PocketGuardChecker.evaluatePocketState(
                hasProx = true,
                isNear = true,
                hasAccel = true,
                accelX = 0.1f,
                accelY = 0.2f,
                accelZ = -9.8f,
            )
        )
    }

    @Test
    fun notCoveredIsNeverInPocket() {
        assertFalse(
            PocketGuardChecker.evaluatePocketState(
                hasProx = true,
                isNear = false,
                hasAccel = true,
                accelX = 0f,
                accelY = 9.81f,
                accelZ = 0f,
            )
        )
    }

    @Test
    fun missingProximityReadingReturnsFalse() {
        assertFalse(
            PocketGuardChecker.evaluatePocketState(
                hasProx = false,
                isNear = true,
                hasAccel = true,
                accelX = 0f,
                accelY = 9.81f,
                accelZ = 0f,
            )
        )
    }

    @Test
    fun coveredWithoutAccelerometerTreatedAsInPocket() {
        assertTrue(
            PocketGuardChecker.evaluatePocketState(
                hasProx = true,
                isNear = true,
                hasAccel = false,
                accelX = 0f,
                accelY = 0f,
                accelZ = 9.81f,
            )
        )
    }
}
