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
fun VersionsScreen(onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf<List<ComparisonRow>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    fun calculate() {
        busy = true
        scope.launch(Dispatchers.Default) {
            rows = compareVersions()
            busy = false
        }
    }

    val headers = mutableListOf("N")
    for (v in Version.entries) headers.add("${v.title}, ${v.complexity}")

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title("Сравнение версий алгоритма Cycle sort")
        Caption("Время сортировки, мс")
        DataTable(
            headers = headers,
            weights = listOf(0.4f, 1f, 1f, 1f),
            rowCount = COMPARISON_SIZES.size,
            modifier = Modifier.fillMaxWidth().height(190.dp)
        ) { row, col ->
            if (col == 0) {
                COMPARISON_SIZES[row].toString()
            } else if (row >= rows.size) {
                ""
            } else {
                val time = rows[row].millis[Version.entries[col - 1]]
                if (time == null) "Слишком велико" else format(time, 3)
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Button({ calculate() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Расчёт") }
            OutlinedButton({ rows = emptyList() }, Modifier.weight(1f).height(52.dp), enabled = !busy) { Text("Очистка") }
            OutlinedButton(onExit, Modifier.weight(1f).height(52.dp)) { Text("Выход") }
        }
    }
}
