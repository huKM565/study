package ru.hukm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР7. Метод Хаффмана",
        state = rememberWindowState(width = 1100.dp, height = 760.dp),
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                HuffmanApp()
            }
        }
    }
}

@Composable
fun HuffmanApp() {
    var messageText by remember { mutableStateOf("В лес ведёт не одна дорога.") }
    var codingResult by remember { mutableStateOf<HuffmanResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = messageText,
            onValueChange = { newText ->
                messageText = newText
                codingResult = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Сообщение") },
        )

        Button(
            onClick = { codingResult = encode(messageText) },
            enabled = messageText.isNotEmpty(),
        ) {
            Text("Закодировать")
        }

        val result = codingResult
        if (result != null) {
            HuffmanOutput(result)
        }
    }
}

@Composable
fun HuffmanOutput(result: HuffmanResult) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Символов в сообщении: ${result.freq.values.sum()}; разных символов: ${result.freq.size}")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.width(250.dp)) {
                CodesTable(result)
            }
            val root = result.root
            if (root != null) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Дерево Хаффмана")
                    Text("0 — слева, 1 — справа.")
                    HuffmanTree(result)
                }
            }
        }
        Text("Закодированное сообщение (${result.encoded.length} бит)")
        SelectionContainer {
            Text(result.encoded, fontFamily = FontFamily.Monospace)
        }
    }
}

fun symbolDisplayName(symbol: Char): String {
    return when (symbol) {
        ' ' -> "пробел"
        '\n' -> "перенос строки"
        '\t' -> "табуляция"
        else -> symbol.toString()
    }
}

@Composable
fun CodesTable(result: HuffmanResult) {
    Text("Таблица кодов")
    Row {
        Text("Символ", Modifier.width(100.dp))
        Text("Частота", Modifier.width(70.dp))
        Text("Код")
    }

    val sortedFreq = result.freq.entries.sortedByDescending { entry -> entry.value }

    for (entry in sortedFreq) {
        val symbol = entry.key
        val freq = entry.value
        val symbolName = symbolDisplayName(symbol)
        val code = result.codes.getValue(symbol)

        Row {
            Text(symbolName, Modifier.width(100.dp))
            Text(freq.toString(), Modifier.width(70.dp))
            Text(code, fontFamily = FontFamily.Monospace)
        }
    }
}
