package ru.hukm

import kotlin.math.*

fun f(x: Double) = ln(x).pow(2.0 / 3.0)

fun thirdDerivative(x: Double): Double {
    val t = ln(x)
    return 2.0 / (3 * x.pow(3)) * (
        2 * t.pow(-1.0 / 3) + t.pow(-4.0 / 3) + 4.0 / 9 * t.pow(-7.0 / 3)
    )
}

data class Interpolation(
    val nodes: List<Double>,
    val p: Double,
    val a: Double,
    val b: Double,
    val c: Double
) {
    fun polynomial(x: Double) = (a * x + b) * x + c

    val exact = f(p)
    val value = polynomial(p)
    val error = abs(exact - value)
    val maximum = thirdDerivative(nodes.first())
    val product = nodes.fold(1.0) { result, x -> result * (p - x) }
    val bound = maximum * abs(product) / 6
}

fun interpolate(nodes: List<Double>, p: Double): Interpolation {
    require(nodes.size == 3 && nodes.all { it.isFinite() && it > 1 })
    require(nodes[0] < nodes[1] && nodes[1] < nodes[2])
    require(p in nodes.first()..nodes.last())
    var a = 0.0
    var b = 0.0
    var c = 0.0
    for (i in nodes.indices) {
        val x = nodes[i]
        val u = nodes[(i + 1) % 3]
        val v = nodes[(i + 2) % 3]
        val weight = f(x) / ((x - u) * (x - v))
        a += weight
        b -= weight * (u + v)
        c += weight * u * v
    }
    return Interpolation(nodes, p, a, b, c)
}
