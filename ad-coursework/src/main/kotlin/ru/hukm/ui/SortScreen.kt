package ru.hukm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.hukm.*

@Composable
fun SortScreen(onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    var nText by remember { mutableStateOf(DEFAULT_N.toString()) }
    var aText by remember { mutableStateOf(format(DEFAULT_A, 1)) }
    var bText by remember { mutableStateOf(format(DEFAULT_B, 1)) }
    var source by remember { mutableStateOf<DoubleArray?>(null) }
    var result by remember { mutableStateOf<SortResult?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun reset() {
        source = null
        result = null
    }

    fun sort() {
        val n = nText.trim().toIntOrNull() ?: return
        val a = parseNumber(aText) ?: return
        val b = parseNumber(bText) ?: return
        if (n < 2 || b <= 0) return
        busy = true
        val existing = source
        scope.launch(Dispatchers.Default) {
            warmUp()
            val data = existing ?: generateLogistic(n, a, b)
            val sortResult = runSort(Version.CLASSIC, data, a, b)
            source = data
            result = sortResult
            busy = false
        }
    }

    fun save() {
        val array = source ?: return
        val file = chooseFile("Сохранение данных", true, "sort.txt") ?: return
        val a = parseNumber(aText) ?: DEFAULT_A
        val b = parseNumber(bText) ?: DEFAULT_B
        saveSortData(file, SortData(array.size, a, b, array, result))
    }

    fun load() {
        val file = chooseFile("Загрузка данных", false, "sort.txt") ?: return
        val data = loadSortData(file)
        nText = data.n.toString()
        aText = format(data.a, 1)
        bText = format(data.b, 1)
        source = data.source
        result = data.result
    }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title("Сортировка данных")
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Field("n", nText) { nText = it; reset() }
                Field("A", aText) { aText = it; reset() }
                Field("B", bText) { bText = it; reset() }
                Caption("ВЗР Logistic", Modifier.padding(top = 8.dp))
                Formula("F(x) = 1 / (1 + exp((A − x) / B))")
                Formula("F⁻¹(u) = A − B · ln(1 / u − 1)")
            }
            Column(Modifier.weight(2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    ArrayTable("Исходный массив", source, Modifier.weight(1f).fillMaxHeight())
                    ArrayTable("Упорядоченный массив", result?.sorted, Modifier.weight(1f).fillMaxHeight())
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    ReadOnlyField("Время, мс", if (result != null) format(result!!.millis, 3) else "", Modifier.weight(1f))
                    ReadOnlyField("Количество сравнений", if (result != null) result!!.comparisons.toString() else "", Modifier.weight(1f))
                    ReadOnlyField("Количество перестановок", if (result != null) result!!.writes.toString() else "", Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Button({ sort() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Сортировка") }
            OutlinedButton({ reset() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Очистка") }
            OutlinedButton({ save() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Сохранить") }
            OutlinedButton({ load() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Загрузить") }
            OutlinedButton(onExit, Modifier.weight(1f).height(52.dp)) { Text("Выход") }
        }
    }
}
