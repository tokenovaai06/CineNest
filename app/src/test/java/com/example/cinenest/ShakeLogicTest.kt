package com.example.cinenest

import com.example.cinenest.data.isShake
import com.example.cinenest.data.spinDelays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeLogicTest {

    @Test
    fun phoneLyingStill_isNotShake() {
        assertFalse(isShake(0f, 0f, 9.81f))
    }

    @Test
    fun strongMovement_isShake() {
        assertTrue(isShake(25f, 10f, 5f))
    }

    @Test
    fun spin_slowsDown() {
        val delays = spinDelays()

        assertEquals(60L, delays.first())
        assertEquals(400L, delays.last())
        assertEquals(delays.sorted(), delays)
    }
}
