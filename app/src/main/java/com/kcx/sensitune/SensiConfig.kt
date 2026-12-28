package com.kcx.sensitune

import kotlin.math.max
import kotlin.math.min

data class SensiConfig(
    val scaleX: Float = 1.0f,
    val scaleY: Float = 1.0f,
    val zoneOnly: Boolean = false,
    val zoneHalf: Int = 0
) {
    fun clamp(): SensiConfig = copy(scaleX = scaleX.coerceIn(1.0f, 20.0f), scaleY = scaleY.coerceIn(1.0f, 20.0f))
    fun scaleDelta(dx: Float, dy: Float): Pair<Float, Float> = (dx * scaleX) to (dy * scaleY)
}
