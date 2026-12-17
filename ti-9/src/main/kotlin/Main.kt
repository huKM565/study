package ru.hukm

import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР9. Метод Лемпела – Зива (LZ77)",
        state = rememberWindowState(width = 900.dp, height = 780.dp),
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                LzApp()
            }
        }
    }
}

@Composable
fun LzApp() {
    var messageText by remember { mutableStateOf("No sweet without some sweat.") }
    var dictionarySizeText by remember { mutableStateOf("64") }
    var bufferSizeText by remember { mutableStateOf("16") }
    var result by remember { mutableStateOf<LzResult?>(null) }
    var decodedVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    fun resetOutput() {
        result = null
        decodedVisible = false
        errorMessage = ""
    }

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
                resetOutput()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Сообщение") },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = dictionarySizeText,
                onValueChange = { newValue ->
                    dictionarySizeText = newValue
                    resetOutput()
                },
                modifier = Modifier.width(200.dp),
                singleLine = true,
                label = { Text("Размер словаря") },
            )

            OutlinedTextField(
                value = bufferSizeText,
                onValueChange = { newValue ->
                    bufferSizeText = newValue
                    resetOutput()
                },
                modifier = Modifier.width(200.dp),
                singleLine = true,
                label = { Text("Размер буфера") },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    val attempt = encodeFromInput(messageText, dictionarySizeText, bufferSizeText)
                    result = attempt.result
                    errorMessage = attempt.errorMessage
                    decodedVisible = false
                },
            ) {
                Text("Закодировать")
            }

            Button(
                onClick = { decodedVisible = true },
                enabled = result != null,
            ) {
                Text("Декодировать")
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }

        val currentResult = result
        if (currentResult != null) {
            Text("Символов в сообщении: ${messageText.length}; кодовых троек: ${currentResult.tokens.size}")

            Text("Закодированная последовательность (смещение, длина, символ)")
            SelectionContainer {
                Text(currentResult.encodedText, fontFamily = FontFamily.Monospace)
            }

            if (decodedVisible) {
                Text("Восстановленное сообщение")
                SelectionContainer {
                    Text(currentResult.decodedText, fontFamily = FontFamily.Monospace)
                }
            }

            TokensTable(currentResult.tokens)
        }
    }
}

@Composable
fun TokensTable(tokens: List<LzToken>) {
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()

    Text("Таблица шагов кодирования")

    Box(Modifier.fillMaxWidth().height(320.dp)) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(end = 12.dp, bottom = 12.dp)
                .horizontalScroll(horizontalScrollState),
        ) {
            Row {
                Text("Шаг", Modifier.width(56.dp))
                Text("Смещение", Modifier.width(96.dp))
                Text("Длина", Modifier.width(72.dp))
                Text("Символ", Modifier.width(96.dp))
                Text("Фрагмент", Modifier.width(120.dp))
                Text("Словарь")
            }

            Column(Modifier.weight(1f).verticalScroll(verticalScrollState)) {
                for (index in tokens.indices) {
                    val token = tokens[index]
                    val stepNumber = index + 1
                    val symbolText = formatSymbol(token.nextSymbol)

                    Row {
                        Text(stepNumber.toString(), Modifier.width(56.dp))
                        Text(token.offset.toString(), Modifier.width(96.dp))
                        Text(token.length.toString(), Modifier.width(72.dp))
                        Text(symbolText, Modifier.width(96.dp))
                        Text(token.fragment, Modifier.width(120.dp), fontFamily = FontFamily.Monospace)
                        Text(token.dictionary, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(verticalScrollState),
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(bottom = 12.dp),
        )
        HorizontalScrollbar(
            adapter = rememberScrollbarAdapter(horizontalScrollState),
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(end = 12.dp),
        )
    }
}
