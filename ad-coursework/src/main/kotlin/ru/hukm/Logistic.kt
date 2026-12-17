package ru.hukm

import kotlin.math.exp
import kotlin.math.ln
import kotlin.random.Random

const val DEFAULT_N = 5000
const val DEFAULT_A = 50.0
const val DEFAULT_B = 10.0

fun logisticCdf(x: Double, a: Double, b: Double): Double {
    return 1.0 / (1.0 + exp((a - x) / b))
}

fun logisticInverse(u: Double, a: Double, b: Double): Double {
    return a - b * ln(1.0 / u - 1.0)
}

fun generateLogistic(n: Int, a: Double, b: Double): DoubleArray {
    val result = DoubleArray(n)
    for (i in 0 until n) {
        var u = Random.nextDouble()
        while (u == 0.0) {
            u = Random.nextDouble()
        }
        result[i] = logisticInverse(u, a, b)
    }
    return result
}
