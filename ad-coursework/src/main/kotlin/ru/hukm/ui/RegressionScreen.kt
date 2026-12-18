package ru.hukm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.hukm.*

@Composable
fun RegressionScreen(onTheory: () -> Unit, onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    var mText by remember { mutableStateOf("12") }
    var observations by remember { mutableStateOf<List<Observation>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val x = DoubleArray(observations.size) { observations[it].x }
    val y = DoubleArray(observations.size) { observations[it].millis }
    val result = if (observations.isEmpty()) null else regression(x, y)

    fun calculate() {
        val m = mText.trim().toIntOrNull()
        if (m == null || m !in 10..15) {
            error = "Введите число наблюдений от 10 до 15."
            return
        }
        error = null
        busy = true
        scope.launch(Dispatchers.Default) {
            observations = runSeries(m)
            busy = false
        }
    }

    fun save() {
        if (observations.isEmpty()) return
        val file = chooseFile("Сохранение данных", true, "series.txt") ?: return
        try {
            saveObservations(file, observations)
        } catch (e: Exception) {
            error = e.message
        }
    }

    fun load() {
        val file = chooseFile("Загрузка данных", false, "series.txt") ?: return
        try {
            val loaded = loadObservations(file)
            if (loaded.size !in 10..15) {
                error = "Допустимо от 10 до 15 наблюдений."
                return
            }
            observations = loaded
            mText = loaded.size.toString()
            error = null
        } catch (_: Exception) {
            error = "Ошибка чтения файла."
        }
    }

    fun fmt(v: Double?, d: Int): String {
        if (v == null) return ""
        return format(v, d)
    }

    val eqText = if (result != null) {
        "y = ${format(result.a0, 6)} + ${format(result.a1, 6)} · x ± ${format(result.delta, 6)}"
    } else {
        ""
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Оценивание коэффициентов уравнения связи",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = mText,
                    onValueChange = { mText = it; error = null },
                    modifier = Modifier.width(240.dp),
                    label = { Text("Объём выборки (10–15)") },
                    singleLine = true
                )
                Text("Исходные статистические данные", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                DataTable(
                    headers = listOf("Номер", "n", "x = n² / 10⁶", "Время y, мс", "x²", "x·y"),
                    weights = listOf(0.6f, 0.8f, 1f, 1f, 1.1f, 1.1f),
                    rowCount = observations.size,
                    modifier = Modifier.fillMaxWidth().height(270.dp),
                    totals = if (result != null) {
                        listOf(
                            "Итого",
                            "",
                            format(result.sumX, 4),
                            format(result.sumY, 3),
                            format(result.sumXX, 4),
                            format(result.sumXY, 4)
                        )
                    } else {
                        null
                    }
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
                if (busy) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                Text("Система нормальных уравнений", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                EquationRow(result?.m?.toString() ?: "", fmt(result?.sumX, 4), fmt(result?.sumY, 4))
                EquationRow(fmt(result?.sumX, 4), fmt(result?.sumXX, 4), fmt(result?.sumXY, 4))
                Text("Коэффициенты уравнения связи", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadBox("a0", fmt(result?.a0, 6), Modifier.weight(1f))
                    ReadBox("a1", fmt(result?.a1, 6), Modifier.weight(1f))
                }
                ReadBox("Уравнение связи с интервалом (95 %)", eqText, Modifier.fillMaxWidth())
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Доверительный интервал, 95 % (α = 0,05)", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadBox("Δ, мс", fmt(result?.delta, 6), Modifier.weight(1f))
                    ReadBox("t Стьюдента", fmt(result?.student, 3), Modifier.weight(1f))
                    ReadBox("f = m − 2", result?.degreesOfFreedom?.toString() ?: "", Modifier.weight(1f))
                }
                if (result != null) {
                    Text(
                        text = "Среднее x = ${fmt(result.meanX, 4)}   Среднее y = ${fmt(result.meanY, 4)} мс\n" +
                            "Sx = ${fmt(result.sx, 6)}   Sy = ${fmt(result.sy, 6)} мс",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text("Точечный график и график уравнения связи", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                RegressionChart(x, y, result, Modifier.fillMaxWidth().weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadBox("Коэффициент корреляции", fmt(result?.correlation, 6), Modifier.weight(1f))
                    ReadBox("Коэффициент детерминации", fmt(result?.determination, 6), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadBox("Коэффициент эластичности", fmt(result?.elasticity, 6), Modifier.weight(1f))
                    ReadBox("Бета-коэффициент", fmt(result?.beta, 6), Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button({ calculate() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Расчёт") }
            OutlinedButton({ observations = emptyList(); error = null }, Modifier.weight(1f).height(52.dp), enabled = !busy) {
                Text("Очистка")
            }
            OutlinedButton({ save() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Сохранить") }
            OutlinedButton({ load() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Загрузить") }
            OutlinedButton(onTheory, Modifier.weight(1f).height(52.dp)) { Text("МНК") }
            OutlinedButton(onExit, Modifier.weight(1f).height(52.dp)) { Text("Выход") }
        }
    }
}

@Composable
private fun ReadBox(label: String, value: String, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        readOnly = true
    )
}

@Composable
private fun EquationRow(a: String, b: String, c: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(a, {}, Modifier.weight(1f), singleLine = true, readOnly = true)
        Text("a0 +", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(b, {}, Modifier.weight(1f), singleLine = true, readOnly = true)
        Text("a1 =", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(c, {}, Modifier.weight(1f), singleLine = true, readOnly = true)
    }
}
