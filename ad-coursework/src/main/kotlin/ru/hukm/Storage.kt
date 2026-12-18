package ru.hukm

import java.io.File

class SortData(val n: Int, val a: Double, val b: Double, val source: DoubleArray, val result: SortResult?)

fun saveSortData(file: File, data: SortData) {
    val lines = mutableListOf(
        "n=${data.n}",
        "A=${data.a}",
        "B=${data.b}",
        "Исходный массив=${data.source.joinToString(";")}"
    )
    val r = data.result
    if (r != null) {
        lines.add("Время=${r.millis}")
        lines.add("Сравнения=${r.comparisons}")
        lines.add("Перестановки=${r.writes}")
        lines.add("Упорядоченный массив=${r.sorted.joinToString(";")}")
    }
    file.writeText(lines.joinToString("\n"))
}

fun loadSortData(file: File): SortData {
    val map = readMap(file)
    val sorted = map["Упорядоченный массив"]
    val res = if (sorted != null) SortResult(
        sorted.split(";").map { it.toDouble() }.toDoubleArray(),
        map.getValue("Время").toDouble(),
        map.getValue("Сравнения").toLong(),
        map.getValue("Перестановки").toLong()
    ) else null
    return SortData(
        map.getValue("n").toInt(),
        map.getValue("A").toDouble(),
        map.getValue("B").toDouble(),
        map.getValue("Исходный массив").split(";").map { it.toDouble() }.toDoubleArray(),
        res
    )
}

fun saveObservations(file: File, list: List<Observation>) {
    file.writeText(
        "m=${list.size}\n" +
            "n=${list.joinToString(";") { it.n.toString() }}\n" +
            "Время=${list.joinToString(";") { it.millis.toString() }}"
    )
}

fun loadObservations(file: File): List<Observation> {
    val map = readMap(file)
    val m = map.getValue("m").toInt()
    val ns = map.getValue("n").split(";").map { it.toInt() }
    val ys = map.getValue("Время").split(";").map { it.toDouble() }
    return List(m) { Observation(ns[it], ys[it]) }
}

private fun readMap(file: File): Map<String, String> {
    val map = mutableMapOf<String, String>()
    for (line in file.readLines()) {
        val i = line.indexOf('=')
        if (i != -1) map[line.substring(0, i)] = line.substring(i + 1)
    }
    return map
}
