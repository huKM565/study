package ru.hukm.ui

import androidx.compose.foundation.layout.*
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
fun VersionsScreen(onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf<List<ComparisonRow>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    val headers = listOf(
        "N",
        "Классический Cycle sort, O(n²)",
        "Места через сортировку индексов, O(n log n)",
        "Места через корзины по F(x), O(n)"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Сравнение версий алгоритма Cycle sort",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text("Время сортировки, мс", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        DataTable(
            headers = headers,
            weights = listOf(0.4f, 1f, 1f, 1f),
            rowCount = COMPARISON_SIZES.size,
            modifier = Modifier.fillMaxWidth().height(190.dp)
        ) { r, c ->
            when {
                c == 0 -> COMPARISON_SIZES[r].toString()
                r >= rows.size -> ""
                c == 1 -> rows[r].classic?.let { format(it, 3) } ?: "Слишком велико"
                c == 2 -> format(rows[r].ranked, 3)
                else -> format(rows[r].logistic, 3)
            }
        }
        if (busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Button(
                onClick = {
                    busy = true
                    scope.launch(Dispatchers.Default) {
                        rows = compareVersions()
                        busy = false
                    }
                },
                modifier = Modifier.weight(1f).height(52.dp),
                enabled = !busy
            ) {
                Text("Расчёт")
            }
            OutlinedButton(
                onClick = { rows = emptyList() },
                modifier = Modifier.weight(1f).height(52.dp),
                enabled = !busy
            ) {
                Text("Очистка")
            }
            OutlinedButton(onExit, Modifier.weight(1f).height(52.dp)) {
                Text("Выход")
            }
        }
    }
}
