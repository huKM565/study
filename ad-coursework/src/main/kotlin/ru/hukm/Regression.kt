package ru.hukm

import kotlin.math.sqrt

class Regression(
    val m: Int,
    val sumX: Double,
    val sumY: Double,
    val sumXX: Double,
    val sumXY: Double,
    val a0: Double,
    val a1: Double,
    val correlation: Double,
    val determination: Double,
    val elasticity: Double,
    val beta: Double
) {
    fun predict(x: Double): Double {
        return a0 + a1 * x
    }
}

fun regression(x: DoubleArray, y: DoubleArray): Regression {
    val m = x.size
    var sumX = 0.0
    var sumY = 0.0
    var sumXX = 0.0
    var sumYY = 0.0
    var sumXY = 0.0
    for (i in 0 until m) {
        sumX += x[i]
        sumY += y[i]
        sumXX += x[i] * x[i]
        sumYY += y[i] * y[i]
        sumXY += x[i] * y[i]
    }
    val denom = m * sumXX - sumX * sumX
    val a1 = (m * sumXY - sumX * sumY) / denom
    val a0 = (sumY - a1 * sumX) / m
    val correlation = (m * sumXY - sumX * sumY) / sqrt(denom * (m * sumYY - sumY * sumY))
    val determination = correlation * correlation

    val meanX = sumX / m
    val meanY = sumY / m
    var sumDx2 = 0.0
    var sumDy2 = 0.0
    for (i in 0 until m) {
        val dx = x[i] - meanX
        val dy = y[i] - meanY
        sumDx2 += dx * dx
        sumDy2 += dy * dy
    }
    val sx = sqrt(sumDx2 / m)
    val sy = sqrt(sumDy2 / m)
    val elasticity = a1 * meanX / meanY
    val beta = a1 * sx / sy

    return Regression(m, sumX, sumY, sumXX, sumXY, a0, a1, correlation, determination, elasticity, beta)
}
