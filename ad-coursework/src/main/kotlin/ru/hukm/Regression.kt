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
    val beta: Double,
    val meanX: Double,
    val meanY: Double,
    val sx: Double,
    val sy: Double,
    val degreesOfFreedom: Int,
    val student: Double,
    val delta: Double
) {
    fun predict(x: Double) = a0 + a1 * x
}

val studentTable = doubleArrayOf(2.306, 2.262, 2.228, 2.201, 2.179, 2.160)

fun regression(x: DoubleArray, y: DoubleArray): Regression {
    val m = x.size
    var sumX = 0.0
    var sumY = 0.0
    var sumXX = 0.0
    var sumXY = 0.0
    for (i in 0 until m) {
        sumX += x[i]
        sumY += y[i]
        sumXX += x[i] * x[i]
        sumXY += x[i] * y[i]
    }
    val meanX = sumX / m
    val meanY = sumY / m
    var dx2 = 0.0
    var dy2 = 0.0
    var dxdy = 0.0
    for (i in 0 until m) {
        val dx = x[i] - meanX
        val dy = y[i] - meanY
        dx2 += dx * dx
        dy2 += dy * dy
        dxdy += dx * dy
    }
    val sx = sqrt(dx2 / m)
    val sy = sqrt(dy2 / m)
    val a1 = dxdy / dx2
    val a0 = meanY - a1 * meanX
    val r = dxdy / sqrt(dx2 * dy2)
    val f = m - 2
    val t = studentTable[f - 8]
    val delta = t * sy / sqrt(m.toDouble())
    return Regression(
        m = m,
        sumX = sumX,
        sumY = sumY,
        sumXX = sumXX,
        sumXY = sumXY,
        a0 = a0,
        a1 = a1,
        correlation = r,
        determination = r * r,
        elasticity = a1 * meanX / meanY,
        beta = a1 * sx / sy,
        meanX = meanX,
        meanY = meanY,
        sx = sx,
        sy = sy,
        degreesOfFreedom = f,
        student = t,
        delta = delta
    )
}
