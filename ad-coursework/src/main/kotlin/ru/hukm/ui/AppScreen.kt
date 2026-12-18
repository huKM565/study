package ru.hukm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppScreen(
    onSort: () -> Unit,
    onVersions: () -> Unit,
    onRegression: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Алгоритм циклической сортировки Cycle sort (Б. К. Хэддон, 1990 г.)",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        OutlinedCard(Modifier.fillMaxWidth().weight(1f)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "Этап 1. Берётся элемент очередной позиции массива — начала цикла. " +
                        "Подсчитывается количество элементов правее него, которые меньше его. " +
                        "Это число определяет место элемента в упорядоченном массиве.",
                    fontSize = 18.sp,
                    lineHeight = 26.sp
                )
                Text(
                    text = "Этап 2. Элемент записывается на найденное место (после равных ему), " +
                        "а вытесненный оттуда элемент становится текущим, и для него место ищется так же. " +
                        "Цикл продолжается, пока очередной элемент не встанет на начальную позицию.",
                    fontSize = 18.sp,
                    lineHeight = 26.sp
                )
                Text(
                    text = "Этап 3. Этапы 1–2 повторяются для всех позиций массива, кроме последней. " +
                        "Каждый элемент записывается в массив не более одного раза, поэтому количество записей минимально.",
                    fontSize = 18.sp,
                    lineHeight = 26.sp
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onSort, Modifier.weight(1f).height(52.dp)) { Text("Упорядочивание данных") }
            Button(onVersions, Modifier.weight(1f).height(52.dp)) { Text("Сравнение версий") }
            Button(onRegression, Modifier.weight(1f).height(52.dp)) { Text("Уравнение связи") }
            OutlinedButton(onExit, Modifier.weight(1f).height(52.dp)) { Text("Выход") }
        }
    }
}
