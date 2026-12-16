package ru.hukm

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.*
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.log2

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Контрольная работа. Вариант 9",
        state = rememberWindowState(width = 1100.dp, height = 680.dp)
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) { CodingApp() }
        }
    }
}

fun number(value: Double) = String.format(Locale.forLanguageTag("ru"), "%.4f", value)

fun symbolName(symbol: Char) = when (symbol) {
    ' ' -> "пробел"
    '\n' -> "перенос"
    '\t' -> "таб."
    else -> symbol.toString()
}

@Composable
fun CodingApp() {
    var text by remember { mutableStateOf(phrase) }
    var fixed by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Result?>(calculate(phrase)) }
    var tree by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun runCalculation() {
        error = ""
        tree = false
        try {
            result = if (fixed) calculate(text, alphabet) else calculate(text)
        } catch (e: IllegalArgumentException) {
            error = e.message.orEmpty()
            result = null
        }
    }

    fun load(value: String, useAlphabet: Boolean) {
        text = value
        fixed = useAlphabet
        runCalculation()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                result = null
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(if (fixed) "Буквы A–H" else "Сообщение") },
            maxLines = 4
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ runCalculation() }) { Text("Закодировать") }
            Button({ load(phrase, false) }) { Text("Вариант 9") }
            Button({ load("ABCDEFGH", true) }) { Text("8 знаков") }
            Button({ load(example, false) }) { Text("Длинный текст") }
            Button({ tree = !tree }, enabled = result != null) {
                Text(if (tree) "К таблице" else "Дерево Хаффмана")
            }
        }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        val r = result ?: return@Column
        val width = ceil(log2(r.freq.size.toDouble())).toInt().coerceAtLeast(1)
        Text("Знаков: ${r.text.length}     Разных: ${r.freq.size}     Энтропия: ${number(r.entropy)} бит/знак     Равномерный код: ${width * r.text.length} бит")
        key(r) {
            if (tree) {
                CodeTree(r)
            } else {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    CodeTable(r, fixed)
                    Column(Modifier.width(484.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BitField("Шеннон – Фано", r, r.shannon, r.shannonBits)
                        BitField("Хаффман", r, r.huffman, r.huffmanBits)
                    }
                }
            }
        }
    }
}

@Composable
fun BitField(title: String, r: Result, codes: Map<Char, String>, initial: String) {
    var bits by remember { mutableStateOf(initial) }
    var answer by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("$title, средняя длина ${number(r.average(codes))} бит/знак")
        OutlinedTextField(bits, { bits = it; answer = "" }, Modifier.fillMaxWidth(),
            label = { Text("Код, ${bits.length} бит") },
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 15.sp),
            minLines = 2, maxLines = 4)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button({
                answer = try {
                    decode(bits, codes)
                } catch (e: IllegalArgumentException) {
                    e.message.orEmpty()
                }
            }, enabled = bits.isNotEmpty()) { Text("Декодировать") }
            if (bits != initial) TextButton({bits = initial; answer = ""}) { Text("Вернуть код") }
        }
        if (answer.isNotEmpty()) SelectionContainer { Text(answer) }
    }
}

@Composable
fun CodeTable(r: Result, fixed: Boolean) {
    val widths = listOf(80, 78, 80, 145, 105)

    @Composable
    fun line(vararg values: String) {
        Row {
            for ((i, value) in values.withIndex()) {
                Text(value, Modifier.width(widths[i].dp))
            }
        }
    }

    SelectionContainer {
        Column {
            line("Знак", if (fixed) "Вес" else "Частота", "p", "Шеннон – Фано", "Хаффман")
            for ((i, entry) in r.freq.entries.withIndex()) {
                val (symbol, count) = entry
                val name = if (fixed) "A${i + 1} ($symbol)" else symbolName(symbol)
                line(
                    name, count.toString(), number(count.toDouble() / r.total),
                    r.shannon.getValue(symbol), r.huffman.getValue(symbol)
                )
            }
        }
    }
}
