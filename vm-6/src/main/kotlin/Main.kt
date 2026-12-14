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
import androidx.compose.ui.text.font.FontFamily
import kotlin.math.ceil
import kotlin.math.abs
import kotlin.math.log10

private const val title = "Численное решение систем линейных уравнений"
private val ink = Color(0xFF152C42)
private val accent = Color(0xFF006965)

fun Double.fmt(digits: Int = 8) = String.format(Locale.ROOT, "%.${digits}f", this).replace('.', ',')
fun String.number() = trim().replace(',', '.').toDoubleOrNull() ?: Double.NaN

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР6. $title",
        state = rememberWindowState(width = 940.dp, height = 915.dp)
    ) {
        MaterialTheme(colorScheme = lightColorScheme(primary = accent, onSurface = ink)) {
            Surface(Modifier.fillMaxSize(), color = Color.White, contentColor = ink) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(26.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Text("СПЕЦИАЛЬНЫЕ ГЛАВЫ МАТЕМАТИКИ     /     ЛР 6     /     ВАРИАНТ 9",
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
    var seidel by remember { mutableStateOf(false) }
    var precision by remember { mutableStateOf("0,001") }
    Row(horizontalArrangement = Arrangement.spacedBy(15.dp), verticalAlignment = Alignment.CenterVertically) {
        FilterChip(!seidel, { seidel = false }, label = { Text("1. Простая итерация") })
        FilterChip(seidel, { seidel = true }, label = { Text("2. Метод Зейделя") })
        OutlinedTextField(precision, { precision = it }, Modifier.width(190.dp),
            singleLine = true, label = { Text("Точность ε") })
    }
    val epsilon = precision.number()
    if (epsilon !in 1e-12..1.0) {
        Text("Введите точность от 10⁻¹² до 1.", color = MaterialTheme.colorScheme.error)
        return
    }
    val result = solve(seidel, epsilon)
    val last = result.steps.last()
    val digits = maxOf(7, ceil(-log10(epsilon)).toInt() + 1)
    Highlight {
        Text(last.x.mapIndexed { i, value -> "x${i + 1} = ${value.fmt(digits)}" }.joinToString("     "),
            style = MaterialTheme.typography.titleMedium)
        Text("Итераций   ${result.steps.size}        q = ${result.q.fmt(6)}        Оценка   ${last.bound.fmt(digits)}        Невязка   ${result.residual.fmt(digits)}")
    }
    Text(if (seidel) "Система после преобразования строк" else "Исходная система", fontWeight = FontWeight.Bold)
    Column {
        for (row in result.rows) {
            val line = buildString {
                for (j in 0 until row.lastIndex) {
                    if (row[j] < 0) append(" − ") else if (j > 0) append(" + ")
                    append("${abs(row[j]).fmt(2)} x${j + 1}")
                }
                append(" = ${row.last().fmt(2)}")
            }
            Text(line, fontFamily = FontFamily.Monospace)
        }
    }
    HorizontalDivider()
    val indices = last.x.indices
    StepRow("k", indices.map { "x${it + 1}" }, "Оценка", true)
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            StepRow("0", indices.map { "0" }, "—")
            for ((i, step) in result.steps.withIndex()) {
                StepRow((i + 1).toString(), step.x.map { it.fmt(digits) }, step.bound.fmt(digits))
            }
        }
    }
}

@Composable
fun StepRow(k: String, values: List<String>, bound: String, header: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        for ((i, text) in (listOf(k) + values + bound).withIndex()) {
            Text(text, Modifier.weight(if (i == 0) 0.3f else 1f),
                color = if (header) accent else ink, fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}
