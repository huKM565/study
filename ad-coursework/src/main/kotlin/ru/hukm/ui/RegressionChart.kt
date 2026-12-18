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
import androidx.compose.ui.graphics.drawscope.clipRect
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
            val w = size.width - left - 12f
            val h = size.height - top - 30f
            val maxX = if (x.isEmpty()) 1.0 else x.max() * 1.05
            val lineMax = if (regression != null) {
                maxOf(regression.predict(0.0), regression.predict(maxX))
            } else {
                0.0
            }
            val maxY = maxOf(y.maxOrNull() ?: 1.0, lineMax) * 1.05

            fun sx(v: Double) = left + (v / maxX * w).toFloat()
            fun sy(v: Double) = top + h - (v / maxY * h).toFloat()

            for (i in 0..5) {
                val gx = maxX / 5 * i
                val px = sx(gx)
                drawLine(gridColor, Offset(px, top), Offset(px, top + h))
                val lx = measurer.measure(format(gx, 1), style)
                drawText(lx, topLeft = Offset(px - lx.size.width / 2, top + h + 6))

                val gy = maxY / 5 * i
                val py = sy(gy)
                drawLine(gridColor, Offset(left, py), Offset(left + w, py))
                val ly = measurer.measure(format(gy, 1), style)
                drawText(ly, topLeft = Offset(left - ly.size.width - 6, py - ly.size.height / 2))
            }

            drawLine(axisColor, Offset(left, top + h), Offset(left + w, top + h), 2f)
            drawLine(axisColor, Offset(left, top), Offset(left, top + h), 2f)

            clipRect(left, top, left + w, top + h) {
                if (regression != null) {
                    val y0 = regression.predict(0.0)
                    val y1 = regression.predict(maxX)

                    drawLine(
                        color = Color.Green,
                        start = Offset(sx(0.0), sy(y0)),
                        end = Offset(sx(maxX), sy(y1)),
                        strokeWidth = 3f
                    )
                }
                for (i in x.indices) {
                    drawCircle(
                        color = Color.Red,
                        radius = 6f,
                        center = Offset(sx(x[i]), sy(y[i]))
                    )
                }
                if (regression != null) {
                    for (i in x.indices) {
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
}
