package ru.hukm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.Locale

@Composable
fun Screen(content: @Composable () -> Unit) {
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
fun SubWindow(
    title: String,
    width: Int,
    height: Int,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    Window(
        onCloseRequest = onClose,
        title = title,
        state = rememberWindowState(width = width.dp, height = height.dp)
    ) {
        Screen(content)
    }
}

@Composable
fun DataTable(
    headers: List<String>,
    weights: List<Float>,
    rowCount: Int,
    modifier: Modifier = Modifier,
    totals: List<String>? = null,
    cell: (Int, Int) -> String
) {
    OutlinedCard(modifier) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                for (c in headers.indices) {
                    Text(
                        text = headers[c],
                        modifier = Modifier.weight(weights[c]),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            HorizontalDivider()
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(rowCount) { r ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
                        for (c in headers.indices) {
                            Text(
                                text = cell(r, c),
                                modifier = Modifier.weight(weights[c]),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            if (totals != null) {
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                    for (c in headers.indices) {
                        Text(
                            text = totals[c],
                            modifier = Modifier.weight(weights[c]),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArrayTable(title: String, values: DoubleArray?, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        DataTable(
            headers = listOf("Номер", "Элемент"),
            weights = listOf(0.7f, 1f),
            rowCount = values?.size ?: 0,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { r, c ->
            if (c == 0) r.toString() else format(values!![r], 4)
        }
    }
}

fun format(value: Double, digits: Int): String {
    return String.format(Locale.US, "%.${digits}f", value).replace('.', ',')
}

fun parseNumber(text: String): Double? {
    return text.trim().replace(',', '.').toDoubleOrNull()
}

fun chooseFile(title: String, save: Boolean, defaultName: String): File? {
    val dialog = FileDialog(null as Frame?, title, if (save) FileDialog.SAVE else FileDialog.LOAD)
    dialog.directory = System.getProperty("user.home")
    dialog.file = defaultName
    dialog.isVisible = true
    return dialog.file?.let { File(dialog.directory, it) }
}
