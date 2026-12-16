package ru.hukm

enum class Curve(val label: String, val caption: String) {
    RECT("Левые прямоугольники", "Высота каждого из четырёх кусков берётся по левому краю"),
    TRAP("Трапеции", "Соседние узлы соединены отрезками прямых"),
    SIMPSON("Симпсон", "По каждой паре кусков проведена парабола через три узла"),
    COTES("Ньютон – Котес", "Через все пять узлов проведена одна кривая");

    val formulas: String
        get() = when (this) {
            RECT -> "I = h · (y₀ + y₁ + y₂ + y₃)"
            TRAP -> "I = h / 2 · (y₀ + 2y₁ + 2y₂ + 2y₃ + y₄)"
            SIMPSON -> "I = h / 3 · (y₀ + 4y₁ + 2y₂ + 4y₃ + y₄)"
            COTES -> "I = (b − a) / 90 · (7y₀ + 32y₁ + 12y₂ + 32y₃ + 7y₄)"
        }
}

private fun segment(x: List<Double>, index: Double): Int {
    val h = (x[4] - x[0]) / 4
    return ((index - x[0]) / h).toInt().coerceIn(0, 3)
}

fun lagrange(xs: List<Double>, ys: List<Double>, t: Double): Double {
    var total = 0.0
    for (i in ys.indices) {
        var term = ys[i]
        for (j in ys.indices) {
            if (j != i) term *= (t - xs[j]) / (xs[i] - xs[j])
        }
        total += term
    }
    return total
}

fun curveAt(x: List<Double>, y: List<Double>, method: Curve, t: Double): Double = when (method) {
    Curve.RECT -> y[segment(x, t)]
    Curve.TRAP -> {
        val i = segment(x, t)
        val local = (t - x[i]) / (x[i + 1] - x[i])
        y[i] + (y[i + 1] - y[i]) * local
    }
    Curve.SIMPSON -> {
        val i = segment(x, t)
        if (i <= 1) lagrange(x.subList(0, 3), y.subList(0, 3), t)
        else lagrange(x.subList(2, 5), y.subList(2, 5), t)
    }
    Curve.COTES -> lagrange(x, y, t)
}
