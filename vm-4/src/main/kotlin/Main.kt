package ru.hukm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.*
import java.util.Locale
import kotlin.math.abs

private const val title = "Численное интегрирование функций"
private val ink = Color(0xFF152C42)
private val accent = Color(0xFF006965)
private val shade = Color(0x33006965)
private val grid = Color(0xFFB9C6C2)

fun Double.fmt(digits: Int = 8) = String.format(Locale.ROOT, "%.${digits}f", this).replace('.', ',')
fun String.number() = trim().replace(',', '.').toDoubleOrNull() ?: Double.NaN

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР4. $title",
        state = rememberWindowState(width = 980.dp, height = 760.dp)
    ) {
        MaterialTheme(colorScheme = lightColorScheme(primary = accent, onSurface = ink)) {
            Surface(Modifier.fillMaxSize(), color = Color.White, contentColor = ink) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Workbench()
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
fun Head(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
}

@Composable
fun Workbench() {
    val xs = remember { defaultX.map { it.fmt(3) }.toMutableStateList() }
    val ys = remember { defaultY.map { it.fmt(5) }.toMutableStateList() }
    var computed by remember { mutableStateOf(true) }
    var method by remember { mutableStateOf(Curve.COTES) }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button({
            for (i in xs.indices) {
                xs[i] = defaultX[i].fmt(3)
                ys[i] = defaultY[i].fmt(5)
            }
            computed = true
        }) { Text("Вариант 9") }
        Button({ computed = true }) { Text("Рассчитать") }
        OutlinedButton({
            for (i in xs.indices) {
                xs[i] = ""
                ys[i] = ""
            }
            computed = false
        }) { Text("Очистить") }
    }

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
    val result = if (computed) runCatching { integrate(x, y) }.getOrNull() else null
    if (result == null) {
        Text(
            if (computed) "Введите числа. Узлы должны возрастать с постоянным шагом."
            else "Заполните таблицу и нажмите «Рассчитать».",
            color = MaterialTheme.colorScheme.error
        )
        return
    }

    Answers(result)
    Charts(x, y, result, method) { method = it }
}

@Composable
fun Charts(x: List<Double>, y: List<Double>, r: Integrals, selected: Curve, onSelect: (Curve) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (method in Curve.entries) {
            if (method == selected) FilledTonalButton({ onSelect(method) }) { Text(method.label) }
            else OutlinedButton({ onSelect(method) }) { Text(method.label) }
        }
    }
    val value = when (selected) {
        Curve.RECT -> r.left
        Curve.TRAP -> r.trapezoids
        Curve.SIMPSON -> r.simpson
        Curve.COTES -> r.cotes
    }
    var zoom by remember { mutableStateOf(true) }
    val measurer = rememberTextMeasurer()
    val axisStyle = TextStyle(color = Color(0xFF546875), fontSize = 11.sp)
    Surface(Modifier.fillMaxWidth(), color = Color(0xFFF3F7F6), shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (zoom) "Масштаб приближён" else "Масштаб от нуля")
                Switch(checked = zoom, onCheckedChange = { zoom = it })
            }
            Canvas(Modifier.fillMaxWidth().height(220.dp)) {
                val left = 68.dp.toPx()
                val right = size.width - 24.dp.toPx()
                val top = 16.dp.toPx()
                val bottom = size.height - 28.dp.toPx()
                val x0 = x.first()
                val x4 = x.last()
                val high = y.max()
                val low = y.min()
                val span = (high - low).let { if (it < 1e-12) maxOf(abs(high) * 0.1, 1.0) else it }
                val floorValue = if (zoom) low - span * 0.35 else minOf(0.0, low * 1.15)
                val ceilValue = if (zoom) high + span * 0.25 else maxOf(0.0, high * 1.15).let {
                    if (it == floorValue) floorValue + 1.0 else it
                }
                fun px(t: Double) = (left + (t - x0) / (x4 - x0) * (right - left)).toFloat()
                fun py(v: Double) = (bottom - (v - floorValue) / (ceilValue - floorValue) * (bottom - top)).toFloat()
                val baseY = if (zoom) bottom else py(0.0)
                val yDigits = if (ceilValue - floorValue < 1.0) 3 else 2

                drawLine(grid, Offset(left, top), Offset(left, bottom), 1.dp.toPx())
                for (level in 0..4) {
                    val v = floorValue + (ceilValue - floorValue) * level / 4
                    val yPos = py(v)
                    drawLine(if (level == 0) grid else Color(0xFFE2EAE8), Offset(left, yPos), Offset(right, yPos), 1.dp.toPx())
                    val measured = measurer.measure(v.fmt(yDigits), axisStyle)
                    drawText(
                        measured,
                        topLeft = Offset(left - measured.size.width - 8.dp.toPx(), yPos - measured.size.height / 2f)
                    )
                }
                if (!zoom && floorValue < 0.0 && ceilValue > 0.0) {
                    drawLine(grid, Offset(left, baseY), Offset(right, baseY), 1.5.dp.toPx())
                }

                val area = Path()
                if (selected == Curve.RECT) {
                    for (i in 0..3) {
                        area.moveTo(px(x[i]), baseY)
                        area.lineTo(px(x[i]), py(y[i]))
                        area.lineTo(px(x[i + 1]), py(y[i]))
                        area.lineTo(px(x[i + 1]), baseY)
                        area.close()
                    }
                } else {
                    area.moveTo(px(x0), baseY)
                    val steps = 200
                    for (k in 0..steps) {
                        val t = x0 + (x4 - x0) * k / steps
                        area.lineTo(px(t), py(curveAt(x, y, selected, t)))
                    }
                    area.lineTo(px(x4), baseY)
                    area.close()
                }
                drawPath(area, shade)
                drawPath(area, accent, style = Stroke(width = 2.dp.toPx()))
                for (i in 0..4) {
                    val xi = px(x[i])
                    val yi = py(y[i])
                    drawLine(Color(0xFFD5E1DE), Offset(xi, yi), Offset(xi, bottom), 1.dp.toPx())
                    drawCircle(Color.White, 5.dp.toPx(), Offset(xi, yi))
                    drawCircle(accent, 5.dp.toPx(), Offset(xi, yi), style = Stroke(width = 2.dp.toPx()))
                    val measured = measurer.measure(x[i].fmt(3), axisStyle)
                    drawText(
                        measured,
                        topLeft = Offset(xi - measured.size.width / 2f, bottom + 6.dp.toPx())
                    )
                }
            }
            Text("${selected.label}:   ${selected.formulas}   =   ${value.fmt()}", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Answers(r: Integrals) {
    val items = listOf(
        "Ньютона – Котеса" to r.cotes,
        "Левых прямоугольников" to r.left,
        "Трапеций" to r.trapezoids,
        "Симпсона" to r.simpson
    )
    Highlight {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Head("Результаты")
            Text("Шаг h = ${r.h.fmt(3)}", color = accent, fontWeight = FontWeight.Medium)
        }
        for ((name, value) in items) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(name)
                Text(value.fmt(), fontWeight = FontWeight.Bold)
            }
        }
    }
}
