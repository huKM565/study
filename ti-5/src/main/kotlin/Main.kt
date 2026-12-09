package ru.hukm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Дискретное преобразование сигналов",
        state = rememberWindowState(width = 820.dp, height = 700.dp),
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                App()
            }
        }
    }
}

@Composable
fun App() {
    var amplitude1Text by remember { mutableStateOf("9") }
    var amplitude2Text by remember { mutableStateOf("5") }
    var frequency1Text by remember { mutableStateOf("5") }
    var frequency2Text by remember { mutableStateOf("9") }
    var phase1Text by remember { mutableStateOf("10") }
    var phase2Text by remember { mutableStateOf("40") }
    var reserveFactorText by remember { mutableStateOf("1,25") }
    var durationText by remember { mutableStateOf("1") }

    var message by remember { mutableStateOf("") }
    var conversion by remember { mutableStateOf<Conversion?>(null) }

    fun calculate() {
        val result = calculateConversion(
            amplitude1Text = amplitude1Text,
            amplitude2Text = amplitude2Text,
            frequency1Text = frequency1Text,
            frequency2Text = frequency2Text,
            phase1Text = phase1Text,
            phase2Text = phase2Text,
            reserveFactorText = reserveFactorText,
            durationText = durationText,
        )
        conversion = result.conversion
        message = result.message
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("u(t) = Um1·cos(ω1·t + φ01) + Um2·cos(ω2·t + φ02)")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField("Um1, В", amplitude1Text) { amplitude1Text = it }
            NumberField("Um2, В", amplitude2Text) { amplitude2Text = it }
            NumberField("F1, кГц", frequency1Text) { frequency1Text = it }
            NumberField("F2, кГц", frequency2Text) { frequency2Text = it }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField("φ01, град", phase1Text) { phase1Text = it }
            NumberField("φ02, град", phase2Text) { phase2Text = it }
            NumberField("k (fд = k·2Fmax)", reserveFactorText) { reserveFactorText = it }
            NumberField("Интервал, мс", durationText) { durationText = it }
        }

        Button(onClick = ::calculate) {
            Text("Преобразовать")
        }
        Text(message)

        val result = conversion
        if (result != null) {
            val scale = findPlotScale(result)
            val duration = result.originalPoints.last().time

            GraphLegend()
            Text("U, В: от −${roundToFourDecimals(scale)} до +${roundToFourDecimals(scale)}")

            SignalPlot(
                result = result,
                scale = scale,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
            TimeLabels(duration)
        }
    }
}

@Composable
fun NumberField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.width(180.dp),
        label = { Text(label) },
        singleLine = true,
    )
}

@Composable
fun GraphLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Исходный", color = Color(0xFF008000))
        Text("Отсчёты", color = Color.Red)
        Text("Восстановленный", color = Color.Blue)
    }
}

@Composable
fun TimeLabels(duration: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("0")
        Text("t, мс")
        Text("${roundToFourDecimals(duration * 1000)}")
    }
}

@Composable
fun SignalPlot(result: Conversion, scale: Double, modifier: Modifier) {
    Canvas(modifier.padding(8.dp)) {
        val duration = result.originalPoints.last().time
        val centerY = size.height / 2

        fun position(point: Point): Offset {
            val x = point.time / duration * size.width
            val relativeVoltage = point.voltage / scale
            val y = centerY * (1 - relativeVoltage)
            return Offset(x.toFloat(), y.toFloat())
        }

        fun drawCurve(points: List<Point>, color: Color, width: Float, dashed: Boolean = false) {
            for (index in 1 until points.size) {
                if (dashed && (index - 1) % 20 >= 12) {
                    continue
                }
                val start = position(points[index - 1])
                val end = position(points[index])
                drawLine(color, start, end, strokeWidth = width)
            }
        }

        drawLine(
            color = Color.LightGray,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
        )
        drawLine(
            color = Color.LightGray,
            start = Offset.Zero,
            end = Offset(0f, size.height),
        )

        drawCurve(result.originalPoints, Color(0xFF008000), 3f)

        for (sample in result.samplePoints) {
            val coordinates = position(sample)
            val baseline = Offset(coordinates.x, centerY)
            drawLine(Color.Red, baseline, coordinates)
            drawCircle(Color.Red, 3f, coordinates)
        }

        drawCurve(result.restoredPoints, Color.Blue, 2f, dashed = true)
    }
}
