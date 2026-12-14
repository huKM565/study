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

private const val title = "Численное интегрирование функций"
private val ink = Color(0xFF152C42)
private val accent = Color(0xFF006965)

fun Double.fmt(digits: Int = 8) = String.format(Locale.ROOT, "%.${digits}f", this).replace('.', ',')
fun String.number() = trim().replace(',', '.').toDoubleOrNull() ?: Double.NaN

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР4. $title",
        state = rememberWindowState(width = 940.dp, height = 670.dp)
    ) {
        MaterialTheme(colorScheme = lightColorScheme(primary = accent, onSurface = ink)) {
            Surface(Modifier.fillMaxSize(), color = Color.White, contentColor = ink) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(26.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Text("СПЕЦИАЛЬНЫЕ ГЛАВЫ МАТЕМАТИКИ     /     ЛР 4     /     ВАРИАНТ 9",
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
    val xs = remember { defaultX.map { it.fmt(3) }.toMutableStateList() }
    val ys = remember { defaultY.map { it.fmt(5) }.toMutableStateList() }
    Text("Таблица 4.10   ·   Пять равноотстоящих узлов")
    for ((row, inputs) in listOf(xs, ys).withIndex()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (i in inputs.indices) {
                OutlinedTextField(inputs[i], { inputs[i] = it }, Modifier.weight(1f), singleLine = true,
                    label = { Text(if (row == 0) "x[$i]" else "y[$i]") })
            }
        }
    }
    val x = xs.map { it.number() }
    val y = ys.map { it.number() }
    val result = runCatching { integrate(x, y) }.getOrNull()
    if (result == null) {
        Text("Введите числа. Узлы должны возрастать с постоянным шагом.", color = MaterialTheme.colorScheme.error)
        return
    }
    Highlight {
        Text("Отрезок [${xs.first()}; ${xs.last()}]       Шаг h = ${result.h.fmt(6)}       Число интервалов n = 4",
            style = MaterialTheme.typography.titleMedium)
    }
    TableRow("Метод", "Веса узлов", "Интеграл", true)
    HorizontalDivider()
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TableRow("Ньютона – Котеса", "(b − a) / 90 × (7, 32, 12, 32, 7)", result.cotes.fmt())
            TableRow("Левых прямоугольников", "h × (1, 1, 1, 1, 0)", result.left.fmt())
            TableRow("Трапеций", "h / 2 × (1, 2, 2, 2, 1)", result.trapezoids.fmt())
            TableRow("Симпсона", "h / 3 × (1, 4, 2, 4, 1)", result.simpson.fmt())
        }
    }
    HorizontalDivider()
    Text("Разность результатов для трапеций и прямоугольников   ${(result.trapezoids - result.left).fmt()}")
}

@Composable
fun TableRow(method: String, weights: String, result: String, header: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        val color = if (header) accent else ink
        Text(method, Modifier.weight(1.1f), color)
        Text(weights, Modifier.weight(1.4f), color)
        Text(result, Modifier.weight(0.65f), color, fontWeight = FontWeight.Bold)
    }
}
