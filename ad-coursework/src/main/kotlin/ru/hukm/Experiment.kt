package ru.hukm

import kotlin.random.Random

enum class Version(val title: String, val complexity: String) {
    CLASSIC("Классический Cycle sort", "O(n²)"),
    RANKED("Места через сортировку индексов", "O(n log n)"),
    LOGISTIC("Места через корзины по F(x)", "O(n)")
}

class SortResult(
    val sorted: DoubleArray,
    val millis: Double,
    val comparisons: Long,
    val writes: Long
)

fun runSort(version: Version, source: DoubleArray, a: Double, b: Double): SortResult {
    val array = source.copyOf()
    val startTime = System.nanoTime()
    val stats = when (version) {
        Version.CLASSIC -> cycleSort(array)
        Version.RANKED -> cycleSortRanked(array)
        Version.LOGISTIC -> cycleSortLogistic(array, a, b)
    }
    val millis = (System.nanoTime() - startTime) / 1_000_000.0
    return SortResult(array, millis, stats.comparisons, stats.writes)
}

private var warmedUp = false

fun warmUp() {
    if (warmedUp) return
    for (step in 1..5) {
        val source = generateLogistic(3000, DEFAULT_A, DEFAULT_B)
        for (version in Version.entries) {
            runSort(version, source, DEFAULT_A, DEFAULT_B)
        }
    }
    warmedUp = true
}

val COMPARISON_SIZES = listOf(1_000, 10_000, 100_000, 1_000_000)
const val CLASSIC_LIMIT = 100_000

class ComparisonRow(val n: Int, val millis: Map<Version, Double?>)

fun compareVersions(): List<ComparisonRow> {
    warmUp()
    val rows = mutableListOf<ComparisonRow>()
    for (n in COMPARISON_SIZES) {
        val source = generateLogistic(n, DEFAULT_A, DEFAULT_B)
        val times = mutableMapOf<Version, Double?>()
        for (version in Version.entries) {
            if (version == Version.CLASSIC && n > CLASSIC_LIMIT) {
                times[version] = null
            } else {
                times[version] = runSort(version, source, DEFAULT_A, DEFAULT_B).millis
            }
        }
        rows.add(ComparisonRow(n, times))
    }
    return rows
}

const val MIN_REGRESSION_SAMPLE = 10
const val MAX_REGRESSION_SAMPLE = 15
const val DEFAULT_SAMPLE = 12
const val SAMPLE_RANGE = "$MIN_REGRESSION_SAMPLE–$MAX_REGRESSION_SAMPLE"
const val MIN_SIZE = 1_000
const val MAX_SIZE = 20_000

class Observation(val n: Int, val millis: Double) {
    val x: Double
        get() = n.toDouble() * n / 1_000_000.0
}

fun runSeries(m: Int): List<Observation> {
    require(m in MIN_REGRESSION_SAMPLE..MAX_REGRESSION_SAMPLE) {
        "Допустимый объём выборки — $SAMPLE_RANGE наблюдений."
    }
    warmUp()
    val sizes = IntArray(m)
    for (i in 0 until m) {
        sizes[i] = Random.nextInt(MIN_SIZE, MAX_SIZE + 1)
    }
    sizes.sort()
    val observations = mutableListOf<Observation>()
    for (n in sizes) {
        val source = generateLogistic(n, DEFAULT_A, DEFAULT_B)
        val result = runSort(Version.CLASSIC, source, DEFAULT_A, DEFAULT_B)
        observations.add(Observation(n, result.millis))
    }
    return observations
}
