package ru.hukm.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
        Surface(Modifier.fillMaxSize()) { content() }
    }
}

@Composable
fun SubWindow(title: String, width: Int, height: Int, onClose: () -> Unit, content: @Composable () -> Unit) {
    Window(onCloseRequest = onClose, title = title, state = rememberWindowState(width = width.dp, height = height.dp)) {
        Screen(content)
    }
}

@Composable
fun Title(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.fillMaxWidth(), fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun Field(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true)
}

@Composable
fun ReadOnlyField(label: String, value: String, modifier: Modifier = Modifier) {
    OutlinedTextField(value, {}, modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true, readOnly = true)
}

@Composable
fun Formula(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, textAlign = TextAlign.Center, fontSize = 17.sp, lineHeight = 24.sp)
    }
}

@Composable
fun DataTable(
    headers: List<String>,
    weights: List<Float>,
    rowCount: Int,
    modifier: Modifier = Modifier,
    totals: List<String>? = null,
    cell: (row: Int, column: Int) -> String
) {
    OutlinedCard(modifier) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                for (col in headers.indices) {
                    Text(headers[col], Modifier.weight(weights[col]), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider()
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(rowCount) { row ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
                        for (col in headers.indices) {
                            Text(cell(row, col), Modifier.weight(weights[col]), fontSize = 13.sp)
                        }
                    }
                }
            }
            if (totals != null) {
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                    for (col in headers.indices) {
                        Text(totals[col], Modifier.weight(weights[col]), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ArrayTable(title: String, values: DoubleArray?, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Caption(title)
        DataTable(
            headers = listOf("Номер", "Элемент"),
            weights = listOf(0.7f, 1f),
            rowCount = values?.size ?: 0,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { row, col ->
            if (col == 0) row.toString() else format(values!![row], 4)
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
    val parent: Frame? = null
    val dialog = FileDialog(parent, title, if (save) FileDialog.SAVE else FileDialog.LOAD)
    dialog.directory = System.getProperty("user.home")
    dialog.file = defaultName
    dialog.isVisible = true
    val fileName = dialog.file ?: return null
    return File(dialog.directory, fileName)
}
