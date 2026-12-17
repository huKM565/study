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
import kotlinx.coroutines.withContext
import ru.hukm.*

@Composable
fun RegressionScreen(onTheory: () -> Unit, onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    var mText by remember { mutableStateOf(DEFAULT_SAMPLE.toString()) }
    var observations by remember { mutableStateOf<List<Observation>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val x = DoubleArray(observations.size)
    val y = DoubleArray(observations.size)
    for (i in observations.indices) {
        x[i] = observations[i].x
        y[i] = observations[i].millis
    }
    val calculation = remember(observations) {
        if (observations.isEmpty()) null else runCatching { regression(x, y) }
    }
    val result = calculation?.getOrNull()

    fun calculate() {
        val m = mText.trim().toIntOrNull()
        if (m == null || m !in MIN_REGRESSION_SAMPLE..MAX_REGRESSION_SAMPLE) {
            error = "Введите число наблюдений ($SAMPLE_RANGE)."
            return
        }
        error = null
        busy = true
        scope.launch {
            try {
                observations = withContext(Dispatchers.Default) { runSeries(m) }
            } catch (e: Exception) {
                error = e.message ?: "Не удалось провести эксперимент."
            } finally {
                busy = false
            }
        }
    }

    fun save() {
        if (observations.isEmpty()) return
        val file = chooseFile("Сохранение данных", true, "series.txt") ?: return
        runCatching { saveObservations(file, observations) }
            .onFailure { error = "Не удалось сохранить данные: ${it.message}" }
    }

    fun load() {
        val file = chooseFile("Загрузка данных", false, "series.txt") ?: return
        runCatching {
            val loaded = loadObservations(file)
            regression(loaded.map { it.x }.toDoubleArray(), loaded.map { it.millis }.toDoubleArray())
            loaded
        }.onSuccess { loaded ->
            observations = loaded
            mText = loaded.size.toString()
            error = null
        }.onFailure { error = "Не удалось загрузить данные: ${it.message}" }
    }

    fun show(value: Double?, digits: Int) = when {
        value == null -> ""
        !value.isFinite() -> "Не определён"
        else -> format(value, digits)
    }

    val equationText = if (result != null) {
        "y = ${format(result.a0, 6)} + ${format(result.a1, 6)} · x ± ${format(result.delta, 6)}"
    } else ""

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("Оценивание коэффициентов уравнения связи")
        val message = error ?: calculation?.exceptionOrNull()?.message
        if (message != null) Text(message, color = MaterialTheme.colorScheme.error)
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(
                Modifier.weight(1.15f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Field("Объём выборки ($SAMPLE_RANGE)", mText, Modifier.width(240.dp)) { mText = it; error = null }
                Caption("Исходные статистические данные")
                DataTable(
                    headers = listOf("Номер", "n", "x = n² / 10⁶", "Время y, мс", "x²", "x·y"),
                    weights = listOf(0.6f, 0.8f, 1f, 1f, 1.1f, 1.1f),
                    rowCount = observations.size,
                    modifier = Modifier.fillMaxWidth().height(270.dp),
                    totals = result?.let {
                        listOf("Итого", "", format(it.sumX, 4), format(it.sumY, 3),
                            format(it.sumXX, 4), format(it.sumXY, 4))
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
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                Caption("Система нормальных уравнений")
                Equation(if (result != null) result.m.toString() else "", show(result?.sumX, 4), show(result?.sumY, 4))
                Equation(show(result?.sumX, 4), show(result?.sumXX, 4), show(result?.sumXY, 4))
                Caption("Коэффициенты уравнения связи")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyField("a0", show(result?.a0, 6), Modifier.weight(1f))
                    ReadOnlyField("a1", show(result?.a1, 6), Modifier.weight(1f))
                }
                ReadOnlyField("Уравнение связи с интервалом (95 %)", equationText)
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Caption("Доверительный интервал, 95 % (α = 0,05)")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyField("Δ, мс", show(result?.delta, 6), Modifier.weight(1f))
                    ReadOnlyField("t Стьюдента", show(result?.student, 6), Modifier.weight(1f))
                    ReadOnlyField("f = m − 2", result?.degreesOfFreedom?.toString() ?: "", Modifier.weight(1f))
                }
                if (result != null) {
                    Text("Среднее x = ${show(result.meanX, 4)}     Среднее y = ${show(result.meanY, 4)} мс\n" +
                        "Sx = ${show(result.sx, 6)}     Sy = ${show(result.sy, 6)} мс     Δ = t · Sy / √m",
                        style = MaterialTheme.typography.bodyMedium)
                }
                Caption("Точечный график и график уравнения связи")
                RegressionChart(x, y, result, Modifier.fillMaxWidth().weight(1f))
                Text("По горизонтали x = n² / 10⁶, по вертикали время в мс.\n" +
                    "Красные точки — замеры, зелёная линия — расчёт, пунктир — границы интервала.",
                    style = MaterialTheme.typography.bodySmall)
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
            OutlinedButton({ observations = emptyList(); error = null }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Очистка") }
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
