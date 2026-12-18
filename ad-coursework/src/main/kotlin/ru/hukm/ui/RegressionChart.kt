package ru.hukm.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.hukm.Regression

@Composable
fun RegressionChart(
    x: DoubleArray,
    y: DoubleArray,
    regression: Regression?,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val axisColor = MaterialTheme.colorScheme.onSurface
    val style = TextStyle(fontSize = 12.sp, color = axisColor)

    OutlinedCard(modifier) {
        Canvas(Modifier.fillMaxSize().padding(16.dp)) {
            val left = 56f
            val top = 12f
            val w = size.width - left - 24f
            val h = size.height - top - 30f
            val maxX = (x.maxOrNull() ?: 1.0) * 1.1
            val maxY = (y.maxOrNull() ?: 1.0) * 1.1

            fun sx(v: Double) = left + (v / maxX * w).toFloat()
            fun sy(v: Double) = top + h - (v / maxY * h).toFloat()

            for (i in 0..5) {
                val gx = maxX / 5 * i
                val px = sx(gx)
                drawLine(gridColor, Offset(px, top), Offset(px, top + h))
                drawText(measurer, format(gx, 1), Offset(px - 18f, top + h + 6f), style)

                val gy = maxY / 5 * i
                val py = sy(gy)
                drawLine(gridColor, Offset(left, py), Offset(left + w, py))
                drawText(measurer, format(gy, 1), Offset(4f, py - 8f), style)
            }

            drawLine(axisColor, Offset(left, top + h), Offset(left + w, top + h), 2f)
            drawLine(axisColor, Offset(left, top), Offset(left, top + h), 2f)

            if (regression != null && x.isNotEmpty()) {
                val xEnd = x.max()
                drawLine(
                    color = Color.Green,
                    start = Offset(sx(0.0), sy(regression.predict(0.0))),
                    end = Offset(sx(xEnd), sy(regression.predict(xEnd))),
                    strokeWidth = 3f
                )
            }

            for (i in x.indices) {
                drawCircle(
                    color = Color.Red,
                    radius = 6f,
                    center = Offset(sx(x[i]), sy(y[i]))
                )
                if (regression != null) {
                    drawCircle(
                        color = Color.Blue,
                        radius = 3.5f,
                        center = Offset(sx(x[i]), sy(regression.predict(x[i])))
                    )
                }
            }
        }
    }
}
