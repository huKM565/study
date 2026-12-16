package ru.hukm

import kotlin.math.abs

val defaultX = listOf(0.341, 0.343, 0.345, 0.347, 0.349)
val defaultY = listOf(2.19279, 2.20295, 2.21311, 2.22327, 2.23343)

data class Integrals(
    val h: Double,
    val length: Double,
    val ends: Double,
    val odd: Double,
    val firstFour: Double,
    val cotes: Double,
    val left: Double,
    val trapezoids: Double,
    val simpson: Double
)

fun integrate(x: List<Double>, y: List<Double>): Integrals {
    require(x.size == 5 && y.size == 5)
    require((x + y).all { it.isFinite() })
    val length = x[4] - x[0]
    val h = length / 4
    require(h > 0)
    for (i in 1..4) {
        val step = x[i] - x[i - 1]
        require(abs(step - h) <= 1e-9 * h)
    }

    val ends = y[0] + y[4]
    val odd = y[1] + y[3]
    val firstFour = y[0] + y[1] + y[2] + y[3]
    val cotes = length / 90 * (7 * ends + 32 * odd + 12 * y[2])
    val left = h * firstFour
    val trapezoids = h / 2 * (ends + 2 * (odd + y[2]))
    val simpson = h / 3 * (ends + 4 * odd + 2 * y[2])
    return Integrals(h, length, ends, odd, firstFour, cotes, left, trapezoids, simpson)
}
