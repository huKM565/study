package ru.hukm

import kotlin.math.abs

val firstSystem = listOf(
    listOf(0.96, -0.05, 0.64, -0.09, -1.49),
    listOf(-0.06, 0.65, -0.36, 0.08, 1.25),
    listOf(0.08, -0.17, 0.55, -0.26, 1.64),
    listOf(0.11, 0.23, -0.06, -1.0 - 0.32, 1.38)
)

val secondSystem = listOf(
    listOf(4.1, 5.8, -5.2, 7.1),
    listOf(3.8, -3.1, 4.1, 5.3),
    listOf(7.8, 5.3, -6.3, 5.8)
)

fun transform(rows: List<List<Double>>): List<List<Double>> {
    val (a, b, c) = rows
    return listOf(
        a.indices.map { b[it] + c[it] },
        a.indices.map { 2 * a[it] - c[it] },
        a.indices.map { a[it] + b[it] - c[it] }
    )
}

data class Step(val x: List<Double>, val bound: Double)

data class Solution(
    val rows: List<List<Double>>,
    val q: Double,
    val steps: List<Step>,
    val residual: Double
)

fun solve(seidel: Boolean, epsilon: Double): Solution {
    require(epsilon.isFinite() && epsilon > 0)
    val original = if (seidel) secondSystem else firstSystem
    val rows = if (seidel) transform(original) else original
    val indices = rows.indices
    val q = indices.maxOf { i ->
        val offDiagonal = indices.filter { it != i }.sumOf { j -> abs(rows[i][j]) }
        offDiagonal / abs(rows[i][i])
    }
    require(q < 1)
    val steps = mutableListOf<Step>()
    var previous = List(rows.size) { 0.0 }
    repeat(1000) {
        val next = previous.toMutableList()
        for (i in indices) {
            var right = rows[i].last()
            for (j in indices) {
                if (j == i) continue
                val value = if (seidel && j < i) next[j] else previous[j]
                right -= rows[i][j] * value
            }
            next[i] = right / rows[i][i]
        }
        val difference = indices.maxOf { abs(next[it] - previous[it]) }
        val bound = q / (1 - q) * difference
        steps.add(Step(next, bound))
        if (bound <= epsilon) {
            val residual = original.maxOf { row ->
                val sum = indices.sumOf { j -> row[j] * next[j] }
                abs(sum - row.last())
            }
            return Solution(rows, q, steps, residual)
        }
        previous = next
    }
    error("Превышено число итераций")
}
