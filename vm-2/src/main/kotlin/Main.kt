package ru.hukm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import java.util.Locale
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs

private const val title = "Интерполяционный полином Лагранжа"
private val ink = Color(0xFF152C42)
private val accent = Color(0xFF006965)

fun Double.fmt(digits: Int = 8) = String.format(Locale.ROOT, "%.${digits}f", this).replace('.', ',')
fun String.number() = trim().replace(',', '.').toDoubleOrNull() ?: Double.NaN

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР2. $title",
        state = rememberWindowState(width = 940.dp, height = 814.dp)
    ) {
        MaterialTheme(colorScheme = lightColorScheme(primary = accent, onSurface = ink)) {
            Surface(Modifier.fillMaxSize(), color = Color.White, contentColor = ink) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(26.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Text("СПЕЦИАЛЬНЫЕ ГЛАВЫ МАТЕМАТИКИ     /     ЛР 2     /     ВАРИАНТ 9",
                        color = accent, style = MaterialTheme.typography.labelLarge)
                    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Calculations()
                }
            }
        }
    }
}

@Composable
fun Highlight(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = Color(0xFFEAF5F2), shape = MaterialTheme.shapes.medium) {
        SelectionContainer {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }
    }
}

@Composable
fun Calculations() {
    val inputs = remember { mutableStateListOf("8", "9", "13", "9,5") }
    val result = runCatching { interpolate(inputs.take(3).map { it.number() }, inputs[3].number()) }.getOrNull()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("f(x) = (ln x)²ᐟ³", style = MaterialTheme.typography.titleLarge)
        for (i in inputs.indices) {
            OutlinedTextField(inputs[i], { inputs[i] = it }, Modifier.weight(1f),
                singleLine = true, label = { Text(listOf("x₀", "x₁", "x₂", "p")[i]) })
        }
    }
    if (result == null) {
        Text("Требуется 1 < x₀ < x₁ < x₂ и x₀ ≤ p ≤ x₂.", color = MaterialTheme.colorScheme.error)
        return
    }
    Highlight {
        val sign = if (result.c < 0) "−" else "+"
        Text("L₂(x) = ${result.a.fmt()} x² + ${result.b.fmt()} x $sign ${abs(result.c).fmt()}",
            style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val labels = listOf("f(p)", "L₂(p)", "Погрешность", "Верхняя граница")
            val values = listOf(result.exact, result.value, result.error, result.bound)
            for (i in values.indices) {
                Column {
                    Text(labels[i], color = accent)
                    Text(values[i].fmt(10), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Text("●  Функция f(x)", color = accent)
        Text("┄  Полином L₂(x)", color = Color(0xFFC44111))
        Text("Точка p = ${inputs[3]}", color = ink)
    }
    Graph(result, false)
    Text("Разность L₂(x) − f(x)", fontWeight = FontWeight.Bold)
    Graph(result, true)
}

@Composable
fun Graph(result: Interpolation, difference: Boolean) {
    val start = result.nodes.first()
    val end = result.nodes.last()
    val xs = (0..400).map { start + (end - start) * it / 400 }
    val values = xs.map { f(it) }
    val polynomial = xs.map { result.polynomial(it) }
    val errors = xs.indices.map { polynomial[it] - values[it] }
    val range = if (difference) errors else values + polynomial
    val low = range.min()
    val high = range.max()
    val orange = Color(0xFFC44111)
    val grid = Color(0xFFDBE3E8)
    val digits = if (difference) 5 else 3
    Row(Modifier.fillMaxWidth().height(if (difference) 118.dp else 186.dp)) {
        Column(Modifier.width(90.dp).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            for (i in 0..2) Text((high - i * (high - low) / 2).fmt(digits), style = MaterialTheme.typography.bodySmall)
        }
        Canvas(Modifier.weight(1f).fillMaxHeight().padding(vertical = 9.dp, horizontal = 6.dp)) {
            fun xPos(x: Double) = ((x - start) / (end - start)).toFloat() * size.width
            fun yPos(y: Double) = ((high - y) / (high - low).coerceAtLeast(1e-16)).toFloat() * size.height
            fun curve(ys: List<Double>, color: Color, dashed: Boolean = false) {
                val path = Path()
                path.moveTo(0f, yPos(ys.first()))
                for (i in 1..xs.lastIndex) path.lineTo(xPos(xs[i]), yPos(ys[i]))
                val dash = if (dashed) PathEffect.dashPathEffect(floatArrayOf(9f, 7f)) else null
                drawPath(path, color, style = Stroke(width = 2.5f, pathEffect = dash))
            }
            for (i in 0..4) {
                val y = size.height * i / 4
                drawLine(grid, Offset(0f, y), Offset(size.width, y))
            }
            if (difference) {
                drawLine(ink, Offset(0f, yPos(0.0)), Offset(size.width, yPos(0.0)))
                curve(errors, orange)
            } else {
                curve(values, accent)
                curve(polynomial, orange, true)
            }
            for (x in result.nodes) {
                drawCircle(accent, 4f, Offset(xPos(x), yPos(if (difference) 0.0 else f(x))))
            }
            val px = xPos(result.p)
            drawLine(ink, Offset(px, 0f), Offset(px, size.height))
            drawCircle(ink, 4f, Offset(px, yPos(if (difference) result.value - result.exact else result.value)))
        }
    }
    Row(Modifier.fillMaxWidth().padding(start = 85.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        for (i in 0..5) Text((start + i * (end - start) / 5).fmt(2), style = MaterialTheme.typography.bodySmall)
    }
}
