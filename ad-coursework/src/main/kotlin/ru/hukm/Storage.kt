package ru.hukm

import java.io.File

class SortData(
    val n: Int,
    val a: Double,
    val b: Double,
    val source: DoubleArray,
    val result: SortResult?
)

fun saveSortData(file: File, data: SortData) {
    val lines = mutableListOf<String>()
    lines.add("n=${data.n}")
    lines.add("A=${data.a}")
    lines.add("B=${data.b}")
    lines.add("Исходный массив=${data.source.joinToString(";")}")
    val result = data.result
    if (result != null) {
        lines.add("Время=${result.millis}")
        lines.add("Сравнения=${result.comparisons}")
        lines.add("Перестановки=${result.writes}")
        lines.add("Упорядоченный массив=${result.sorted.joinToString(";")}")
    }
    file.writeText(lines.joinToString("\n"))
}

fun loadSortData(file: File): SortData {
    val values = readValues(file)
    var result: SortResult? = null
    val sortedText = values["Упорядоченный массив"]
    if (sortedText != null) {
        result = SortResult(
            parseArray(sortedText),
            values.getValue("Время").toDouble(),
            values.getValue("Сравнения").toLong(),
            values.getValue("Перестановки").toLong()
        )
    }
    return SortData(
        values.getValue("n").toInt(),
        values.getValue("A").toDouble(),
        values.getValue("B").toDouble(),
        parseArray(values.getValue("Исходный массив")),
        result
    )
}

fun saveObservations(file: File, observations: List<Observation>) {
    val sizes = mutableListOf<String>()
    val times = mutableListOf<String>()
    for (o in observations) {
        sizes.add(o.n.toString())
        times.add(o.millis.toString())
    }
    val lines = listOf(
        "m=${observations.size}",
        "n=${sizes.joinToString(";")}",
        "Время=${times.joinToString(";")}"
    )
    file.writeText(lines.joinToString("\n"))
}

fun loadObservations(file: File): List<Observation> {
    val values = readValues(file)
    val m = values.getValue("m").toInt()
    require(m in MIN_REGRESSION_SAMPLE..MAX_REGRESSION_SAMPLE) {
        "Допустимый объём выборки — $SAMPLE_RANGE наблюдений."
    }
    val sizes = values.getValue("n").split(";").map { it.toInt() }
    val times = parseArray(values.getValue("Время"))
    require(sizes.size == m && times.size == m) {
        "Число размеров и замеров времени должно совпадать с объёмом выборки."
    }
    require(sizes.all { it > 0 } && times.all { it.isFinite() && it >= 0.0 }) {
        "Проверьте размеры массивов и время сортировки."
    }
    return List(m) { Observation(sizes[it], times[it]) }
}

private fun readValues(file: File): Map<String, String> {
    val map = mutableMapOf<String, String>()
    for (line in file.readLines()) {
        val eq = line.indexOf('=')
        if (eq != -1) {
            val key = line.substring(0, eq)
            val value = line.substring(eq + 1)
            map[key] = value
        }
    }
    return map
}

private fun parseArray(text: String): DoubleArray {
    val parts = text.split(";")
    val result = DoubleArray(parts.size)
    for (i in parts.indices) {
        result[i] = parts[i].toDouble()
    }
    return result
}
