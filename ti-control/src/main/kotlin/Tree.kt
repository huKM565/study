package ru.hukm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CodeTree(result: Result) {
    val measurer = rememberTextMeasurer()
    val depth = result.huffman.values.maxOf { it.length }
    Box(Modifier.horizontalScroll(rememberScrollState())) {
        Canvas(Modifier.size((result.freq.size * 68 + 30).dp, (depth * 78 + 84).dp)) {
            val points = mutableMapOf<Node, Offset>()
            var leaf = 0

            fun position(node: Node, level: Int): Float {
                val x = if (node.one == null || node.zero == null) {
                    val column = leaf++
                    (49 + column * 68).dp.toPx()
                } else {
                    val left = position(node.one, level + 1)
                    val right = position(node.zero, level + 1)
                    (left + right) / 2
                }
                points[node] = Offset(x, (26 + level * 78).dp.toPx())
                return x
            }

            fun label(text: String, point: Offset) {
                val style = TextStyle(color = Color.Black, fontSize = 15.sp)
                val layout = measurer.measure(text, style)
                val shift = Offset(layout.size.width / 2f, layout.size.height / 2f)
                drawText(layout, topLeft = point - shift)
            }

            position(result.root, 0)
            for ((node, start) in points) {
                for ((child, bit) in listOf(node.one to "1", node.zero to "0")) {
                    if (child == null) continue
                    val end = points.getValue(child)
                    val center = (start + end) / 2f
                    drawLine(Color.Black, start, end, 1.dp.toPx())
                    drawCircle(Color.White, 10.dp.toPx(), center)
                    label(bit, center)
                }
            }
            for ((node, point) in points) {
                drawCircle(Color.White, 19.dp.toPx(), point)
                drawCircle(Color.Black, 19.dp.toPx(), point, style = Stroke(1.dp.toPx()))
                label(node.freq.toString(), point)
                if (node.symbol != null) {
                    label(symbolName(node.symbol), point + Offset(0f, 33.dp.toPx()))
                }
            }
        }
    }
}
