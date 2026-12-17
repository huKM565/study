package ru.hukm.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.*
import ru.hukm.Regression

private val POINT_COLOR = Color(0xFFD32F2F)
private val LINE_COLOR = Color(0xFF2E7D32)
private val ESTIMATE_COLOR = Color(0xFF1565C0)

@Composable
fun RegressionChart(x: DoubleArray, y: DoubleArray, regression: Regression?, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val axisColor = MaterialTheme.colorScheme.onSurface
    val labelStyle = TextStyle(fontSize = 12.sp, color = axisColor)

    OutlinedCard(modifier) {
        Canvas(Modifier.fillMaxSize().padding(16.dp)) {
            val left = 56f
            val right = 12f
            val top = 12f
            val bottom = 30f
            val width = size.width - left - right
            val height = size.height - top - bottom

            val gridSteps = 5
            val maxX = if (x.isEmpty()) 1.0 else x.max() * 1.05
            val lowBound = regression?.let { minOf(it.predict(0.0), it.predict(maxX)) - it.delta } ?: 0.0
            val highBound = regression?.let { maxOf(it.predict(0.0), it.predict(maxX)) + it.delta } ?: 0.0
            val minY = minOf(0.0, lowBound) * 1.05
            val maxY = maxOf(y.maxOrNull() ?: 1.0, highBound, 1e-9) * 1.05
            val stepX = maxX / gridSteps
            val stepY = (maxY - minY) / gridSteps

            fun toScreenX(v: Double) = left + (v / maxX * width).toFloat()
            fun toScreenY(v: Double) = top + height - ((v - minY) / (maxY - minY) * height).toFloat()

            for (i in 0..gridSteps) {
                val gx = stepX * i
                val sx = toScreenX(gx)
                drawLine(gridColor, Offset(sx, top), Offset(sx, top + height))
                val label = measurer.measure(format(gx, 1), labelStyle)
                drawText(label, topLeft = Offset(sx - label.size.width / 2, top + height + 6))
            }
            for (i in 0..gridSteps) {
                val gy = minY + stepY * i
                val sy = toScreenY(gy)
                drawLine(gridColor, Offset(left, sy), Offset(left + width, sy))
                val label = measurer.measure(format(gy, 1), labelStyle)
                drawText(label, topLeft = Offset(left - label.size.width - 6, sy - label.size.height / 2))
            }

            drawLine(axisColor, Offset(left, top + height), Offset(left + width, top + height), 2f)
            drawLine(axisColor, Offset(left, top), Offset(left, top + height), 2f)

            clipRect(left, top, left + width, top + height) {
                if (regression != null) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    for (shift in listOf(-regression.delta, regression.delta)) {
                        drawLine(ESTIMATE_COLOR,
                            Offset(toScreenX(0.0), toScreenY(regression.predict(0.0) + shift)),
                            Offset(toScreenX(maxX), toScreenY(regression.predict(maxX) + shift)),
                            strokeWidth = 2f, pathEffect = dash)
                    }
                    drawLine(LINE_COLOR, Offset(toScreenX(0.0), toScreenY(regression.predict(0.0))), Offset(toScreenX(maxX), toScreenY(regression.predict(maxX))), 3f)
                    for (i in x.indices) {
                        drawCircle(ESTIMATE_COLOR, 4f, Offset(toScreenX(x[i]), toScreenY(regression.predict(x[i]))))
                    }
                }
                for (i in x.indices) {
                    drawCircle(POINT_COLOR, 5f, Offset(toScreenX(x[i]), toScreenY(y[i])))
                }
            }
        }
    }
}
