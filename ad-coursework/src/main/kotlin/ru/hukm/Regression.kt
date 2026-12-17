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
    fun predict(x: Double): Double {
        return a0 + a1 * x
    }
}

fun regression(x: DoubleArray, y: DoubleArray): Regression {
    val m = x.size
    require(m == y.size && m in MIN_REGRESSION_SAMPLE..MAX_REGRESSION_SAMPLE) {
        "Для расчёта требуется $SAMPLE_RANGE пар наблюдений."
    }
    require(x.all { it.isFinite() } && y.all { it.isFinite() }) {
        "Наблюдения должны содержать только конечные числа."
    }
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
    var sumDx2 = 0.0
    var sumDy2 = 0.0
    var sumDxDy = 0.0
    for (i in 0 until m) {
        val dx = x[i] - meanX
        val dy = y[i] - meanY
        sumDx2 += dx * dx
        sumDy2 += dy * dy
        sumDxDy += dx * dy
    }
    require(x.any { it != x[0] } && sumDx2.isFinite() && sumDx2 > 0) {
        "Для регрессии нужны разные значения размера массива."
    }
    val sx = sqrt(sumDx2 / m)
    val sy = if (y.all { it == y[0] }) 0.0 else sqrt(sumDy2 / m)
    val a1 = if (sy == 0.0) 0.0 else sumDxDy / sumDx2
    val a0 = meanY - a1 * meanX
    val correlation = if (sy == 0.0) Double.NaN else
        (sumDxDy / sqrt(sumDx2) / sqrt(sumDy2)).coerceIn(-1.0, 1.0)
    val determination = correlation * correlation
    val elasticity = a1 * meanX / meanY
    val beta = a1 * sx / sy
    val degreesOfFreedom = m - 2
    val student = student95(degreesOfFreedom)
    val delta = student * sy / sqrt(m.toDouble())

    return Regression(m, sumX, sumY, sumXX, sumXY, a0, a1, correlation, determination, elasticity, beta,
        meanX, meanY, sx, sy, degreesOfFreedom, student, delta)
}
