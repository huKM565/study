package ru.hukm.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.hukm.*

@Composable
fun RegressionScreen(onTheory: () -> Unit, onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    var mText by remember { mutableStateOf(DEFAULT_SAMPLE.toString()) }
    var observations by remember { mutableStateOf<List<Observation>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    val x = DoubleArray(observations.size)
    val y = DoubleArray(observations.size)
    for (i in observations.indices) {
        x[i] = observations[i].x
        y[i] = observations[i].millis
    }
    val result = if (observations.size >= 2) regression(x, y) else null

    fun calculate() {
        val m = mText.trim().toIntOrNull() ?: return
        if (m < 2) return
        busy = true
        scope.launch(Dispatchers.Default) {
            observations = runSeries(m)
            busy = false
        }
    }

    fun save() {
        if (observations.isEmpty()) return
        val file = chooseFile("Сохранение данных", true, "series.txt") ?: return
        saveObservations(file, observations)
    }

    fun load() {
        val file = chooseFile("Загрузка данных", false, "series.txt") ?: return
        val loaded = loadObservations(file)
        observations = loaded
        mText = loaded.size.toString()
    }

    fun show(value: Double?, digits: Int) = if (value == null) "" else format(value, digits)

    val equationText = if (result != null) "y = ${format(result.a0, 6)} + ${format(result.a1, 6)} · x" else ""

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("Оценивание коэффициентов уравнения связи")
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(
                Modifier.weight(1.15f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Field("Объём выборки", mText, Modifier.width(220.dp)) { mText = it }
                Caption("Исходные статистические данные")
                DataTable(
                    headers = listOf("Номер", "n", "x = n² / 10⁶", "Время y, мс", "x²", "x·y"),
                    weights = listOf(0.6f, 0.8f, 1f, 1f, 1.1f, 1.1f),
                    rowCount = observations.size,
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                ) { row, col ->
                    val o = observations[row]
                    when (col) {
                        0 -> (row + 1).toString()
                        1 -> o.n.toString()
                        2 -> format(o.x, 4)
                        3 -> format(o.millis, 3)
                        4 -> format(o.x * o.x, 2)
                        else -> format(o.x * o.millis, 2)
                    }
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                Caption("Система нормальных уравнений")
                Equation(if (result != null) result.m.toString() else "", show(result?.sumX, 4), show(result?.sumY, 4))
                Equation(show(result?.sumX, 4), show(result?.sumXX, 4), show(result?.sumXY, 4))
                Caption("Коэффициенты уравнения связи")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyField("a0", show(result?.a0, 6), Modifier.weight(1f))
                    ReadOnlyField("a1", show(result?.a1, 6), Modifier.weight(1f))
                }
                ReadOnlyField("Уравнение связи", equationText)
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Caption("Точечный график и график уравнения связи")
                RegressionChart(x, y, result, Modifier.fillMaxWidth().weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyField("Коэффициент корреляции", show(result?.correlation, 6), Modifier.weight(1f))
                    ReadOnlyField("Коэффициент детерминации", show(result?.determination, 6), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyField("Коэффициент эластичности", show(result?.elasticity, 6), Modifier.weight(1f))
                    ReadOnlyField("Бета-коэффициент", show(result?.beta, 6), Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button({ calculate() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Расчёт") }
            OutlinedButton({ observations = emptyList() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Очистка") }
            OutlinedButton({ save() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Сохранить") }
            OutlinedButton({ load() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Загрузить") }
            OutlinedButton(onTheory, Modifier.weight(1f).height(52.dp)) { Text("МНК") }
            OutlinedButton(onExit, Modifier.weight(1f).height(52.dp)) { Text("Выход") }
        }
    }
}

@Composable
private fun Equation(first: String, second: String, third: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, {}, Modifier.weight(1f), singleLine = true, readOnly = true)
        Text("a0 +", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(second, {}, Modifier.weight(1f), singleLine = true, readOnly = true)
        Text("a1 =", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(third, {}, Modifier.weight(1f), singleLine = true, readOnly = true)
    }
}
