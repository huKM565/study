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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ЛР11. Код Хэмминга",
        state = rememberWindowState(width = 1040.dp, height = 800.dp),
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                HammingApp()
            }
        }
    }
}

@Composable
fun HammingApp() {
    var messageText by remember { mutableStateOf("As busy as a bee.") }
    var wordSizeText by remember { mutableStateOf("2") }
    var encoding by remember { mutableStateOf<HammingEncoding?>(null) }
    var decoding by remember { mutableStateOf<HammingDecoding?>(null) }
    var errorMessage by remember { mutableStateOf("") }

    fun resetOutput() {
        encoding = null
        decoding = null
        errorMessage = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { newText ->
                    messageText = newText
                    resetOutput()
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Исходное сообщение") },
            )

            OutlinedTextField(
                value = wordSizeText,
                onValueChange = { newValue ->
                    wordSizeText = newValue
                    resetOutput()
                },
                modifier = Modifier.width(220.dp),
                singleLine = true,
                label = { Text("Длина слова (символов)") },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    val attempt = encodeFromInput(messageText, wordSizeText)
                    encoding = attempt.encoding
                    decoding = null
                    errorMessage = attempt.errorMessage
                },
            ) {
                Text("Закодировать")
            }

            Button(
                onClick = {
                    val current = encoding
                    if (current != null) {
                        encoding = introduceRandomErrors(current)
                        decoding = null
                    }
                },
                enabled = encoding != null,
            ) {
                Text("Внести ошибки")
            }

            Button(
                onClick = {
                    val current = encoding
                    if (current != null) {
                        decoding = decodeAndCorrect(current)
                    }
                },
                enabled = encoding != null,
            ) {
                Text("Исправить и декодировать")
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }

        val currentEncoding = encoding
        if (currentEncoding != null) {
            val firstBlock = currentEncoding.blocks.first()
            val parityCount = firstBlock.encodedBits.size - firstBlock.dataBits.size
            Text(
                "Блоков: ${currentEncoding.blocks.size}; длина блока: " +
                    "${firstBlock.dataBits.size} инф. + $parityCount контр. = ${firstBlock.encodedBits.size} бит",
            )

            if (currentEncoding.erroredMessage.isNotEmpty()) {
                SelectionContainer {
                    Text("Сообщение с ошибками (без исправления): ${currentEncoding.erroredMessage}")
                }
            }

            val currentDecoding = decoding
            if (currentDecoding != null) {
                SelectionContainer {
                    Text("Восстановленное сообщение: ${currentDecoding.restoredMessage}")
                }
            }

            BlocksTable(currentEncoding, currentDecoding)
        }
    }
}

fun formatHighlightedBits(bits: IntArray, errorPosition: Int = 0): AnnotatedString {
    val parityColor = Color(0xFF00695C)
    val errorColor = Color(0xFFC62828)

    return buildAnnotatedString {
        for (index in bits.indices) {
            val position = index + 1
            val bitChar = if (bits[index] == 1) "1" else "0"

            when {
                position == errorPosition -> {
                    withStyle(SpanStyle(color = errorColor, fontWeight = FontWeight.Bold)) {
                        append(bitChar)
                    }
                }
                isPowerOfTwo(position) -> {
                    withStyle(SpanStyle(color = parityColor, fontWeight = FontWeight.Bold)) {
                        append(bitChar)
                    }
                }
                else -> append(bitChar)
            }
        }
    }
}

@Composable
fun BlocksTable(encoding: HammingEncoding, decoding: HammingDecoding?) {
    Text("Таблица блоков (зелёные — контрольные биты, красный — ошибочный бит)")

    Row {
        Text("Слово", Modifier.width(72.dp))
        Text("Двоичный код", Modifier.width(190.dp))
        Text("Код Хэмминга", Modifier.width(235.dp))
        Text("Принятый код", Modifier.width(235.dp))
        Text("Пересчёт контр.", Modifier.width(210.dp))
        Text("Ошибка")
    }

    for (index in encoding.blocks.indices) {
        val block = encoding.blocks[index]
        val correction = decoding?.corrections?.get(index)
        val wordLabel = block.label.replace(" ", "␣")
        val errorText = when {
            correction == null -> "—"
            correction.detectedErrorPosition == 0 -> "нет"
            else -> {
                val sumParts = correction.mismatchedParityPositions.joinToString("+")
                "бит ${correction.detectedErrorPosition} ($sumParts)"
            }
        }

        Row {
            Text(wordLabel, Modifier.width(72.dp), fontFamily = FontFamily.Monospace)
            Text(bitsToString(block.dataBits), Modifier.width(190.dp), fontFamily = FontFamily.Monospace)
            Text(
                formatHighlightedBits(block.encodedBits),
                Modifier.width(235.dp),
                fontFamily = FontFamily.Monospace,
            )
            Text(
                formatHighlightedBits(block.receivedBits, block.injectedErrorPosition),
                Modifier.width(235.dp),
                fontFamily = FontFamily.Monospace,
            )
            Text(
                if (correction != null) formatHighlightedBits(correction.recalculatedBits) else AnnotatedString("—"),
                Modifier.width(210.dp),
                fontFamily = FontFamily.Monospace,
            )
            Text(errorText)
        }
    }
}
