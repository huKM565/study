package ru.hukm

import kotlin.random.Random

class SortResult(
    val sorted: DoubleArray,
    val millis: Double,
    val comparisons: Long,
    val writes: Long
)

fun runSort(source: DoubleArray): SortResult {
    val arr = source.copyOf()
    val t0 = System.nanoTime()
    val st = cycleSort(arr)
    return SortResult(arr, (System.nanoTime() - t0) / 1_000_000.0, st.comparisons, st.writes)
}

private fun measureTime(source: DoubleArray, sort: (DoubleArray) -> SortStats): Double {
    val arr = source.copyOf()
    val t0 = System.nanoTime()
    sort(arr)
    return (System.nanoTime() - t0) / 1_000_000.0
}

val COMPARISON_SIZES = listOf(1_000, 10_000, 100_000, 1_000_000)

class ComparisonRow(
    val n: Int,
    val classic: Double?,
    val ranked: Double,
    val logistic: Double
)

fun compareVersions(): List<ComparisonRow> {
    val rows = mutableListOf<ComparisonRow>()
    for (n in COMPARISON_SIZES) {
        val src = generateLogistic(n, DEFAULT_A, DEFAULT_B)
        val classic = if (n > 100_000) null else measureTime(src) { cycleSort(it) }
        val ranked = measureTime(src) { cycleSortRanked(it) }
        val logistic = measureTime(src) { cycleSortLogistic(it, DEFAULT_A, DEFAULT_B) }
        rows.add(ComparisonRow(n, classic, ranked, logistic))
    }
    return rows
}

class Observation(val n: Int, val millis: Double) {
    val x get() = n.toDouble() * n / 1_000_000.0
}

fun runSeries(m: Int): List<Observation> {
    val sizes = IntArray(m) { Random.nextInt(1_000, 20_001) }
    sizes.sort()
    val list = mutableListOf<Observation>()
    for (n in sizes) {
        val src = generateLogistic(n, DEFAULT_A, DEFAULT_B)
        val res = runSort(src)
        list.add(Observation(n, res.millis))
    }
    return list
}
