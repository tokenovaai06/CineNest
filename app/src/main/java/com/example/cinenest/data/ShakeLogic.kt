package com.example.cinenest.data

import kotlin.math.sqrt

private const val GRAVITY = 9.81f

// A phone that lies still measures about 1 g. A real shake is much stronger.
private const val SHAKE_THRESHOLD_G = 2.2f

fun isShake(x: Float, y: Float, z: Float): Boolean =
    sqrt(x * x + y * y + z * z) / GRAVITY > SHAKE_THRESHOLD_G

// Pauses between posters in milliseconds. They grow, so the spin slows down.
fun spinDelays(steps: Int = 20, first: Long = 60, last: Long = 400): List<Long> =
    List(steps) { step -> first + (last - first) * step * step / ((steps - 1) * (steps - 1)) }
