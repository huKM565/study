package ru.hukm.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        if (n !in 2..100_000 || b <= 0) return
        busy = true
        val existing = source
        scope.launch(Dispatchers.Default) {
            val data = existing ?: generateLogistic(n, a, b)
            val res = runSort(data)
            source = data
            result = res
            busy = false
        }
    }

    fun save() {
        val arr = source ?: return
        val file = chooseFile("Сохранение данных", true, "sort.txt") ?: return
        try {
            val a = parseNumber(aText) ?: DEFAULT_A
            val b = parseNumber(bText) ?: DEFAULT_B
            saveSortData(file, SortData(arr.size, a, b, arr, result))
        } catch (_: Exception) {
        }
    }

    fun load() {
        val file = chooseFile("Загрузка данных", false, "sort.txt") ?: return
        try {
            val data = loadSortData(file)
            nText = data.n.toString()
            aText = format(data.a, 1)
            bText = format(data.b, 1)
            source = data.source
            result = data.result
        } catch (_: Exception) {
        }
    }

    val formulaBox = Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
        .padding(12.dp)

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Сортировка данных",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nText,
                    onValueChange = { nText = it; reset() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("n") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = aText,
                    onValueChange = { aText = it; reset() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("A") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = bText,
                    onValueChange = { bText = it; reset() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("B") },
                    singleLine = true
                )
                Text("ВЗР Logistic", Modifier.padding(top = 8.dp), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("F(x) = 1 / (1 + exp((A − x) / B))", formulaBox, textAlign = TextAlign.Center, fontSize = 17.sp)
                Text("F⁻¹(u) = A − B · ln(1 / u − 1)", formulaBox, textAlign = TextAlign.Center, fontSize = 17.sp)
            }
            Column(
                modifier = Modifier.weight(2f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    ArrayTable("Исходный массив", source, Modifier.weight(1f).fillMaxHeight())
                    ArrayTable("Упорядоченный массив", result?.sorted, Modifier.weight(1f).fillMaxHeight())
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    OutlinedTextField(
                        value = if (result != null) format(result!!.millis, 3) else "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("Время, мс") },
                        singleLine = true,
                        readOnly = true
                    )
                    OutlinedTextField(
                        value = if (result != null) result!!.comparisons.toString() else "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("Количество сравнений") },
                        singleLine = true,
                        readOnly = true
                    )
                    OutlinedTextField(
                        value = if (result != null) result!!.writes.toString() else "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("Количество перестановок") },
                        singleLine = true,
                        readOnly = true
                    )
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
