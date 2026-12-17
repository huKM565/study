package ru.hukm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun countLeaves(node: Node?): Int {
    if (node == null) return 0
    if (node.symbol != null) return 1
    return countLeaves(node.left) + countLeaves(node.right)
}

@Composable
fun HuffmanTree(result: HuffmanResult) {
    val root = result.root ?: return
    val measurer = rememberTextMeasurer()
    val colors = MaterialTheme.colorScheme
    val depth = if (result.freq.size == 1) 0 else result.codes.values.maxOf { it.length }
    val treeWidth = maxOf(360, result.freq.size * 48).dp
    val treeHeight = (depth * 52 + 70).dp

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val zoom = minOf(1f, maxWidth / treeWidth)
        Canvas(Modifier.fillMaxWidth().height(treeHeight * zoom)) {
            scale(zoom, pivot = Offset.Zero) {
                val textStyle = TextStyle(color = colors.onSurface, fontSize = 12.sp)

                fun drawLabel(text: String, center: Offset, background: Color = colors.surface) {
                    val measured = measurer.measure(text, textStyle)
                    val topLeft = center - Offset(measured.size.width / 2f, measured.size.height / 2f)
                    val textSize = Size(measured.size.width.toFloat(), measured.size.height.toFloat())
                    drawRect(background, topLeft, textSize)
                    drawText(measured, topLeft = topLeft)
                }

                fun drawNode(node: Node, x: Float, y: Float, width: Float) {
                    val center = Offset(x + width / 2, y)

                    fun drawBranch(child: Node, bit: String, childX: Float, childWidth: Float) {
                        val childCenter = Offset(childX + childWidth / 2, y + 52.dp.toPx())
                        drawLine(colors.outline, center, childCenter, strokeWidth = 2.dp.toPx())
                        drawLabel(bit, (center + childCenter) / 2f)
                        drawNode(child, childX, childCenter.y, childWidth)
                    }

                    val left = node.left
                    val right = node.right
                    if (left != null && right != null) {
                        val leftWidth = width * countLeaves(left) / countLeaves(node)
                        drawBranch(left, "0", x, leftWidth)
                        drawBranch(right, "1", x + leftWidth, width - leftWidth)
                    }

                    drawCircle(colors.primaryContainer, 18.dp.toPx(), center)
                    drawLabel(node.freq.toString(), center, colors.primaryContainer)
                    val symbol = node.symbol
                    if (symbol != null) {
                        val text = when (symbol) {
                            ' ' -> "пробел"
                            '\n' -> "\\n"
                            '\t' -> "\\t"
                            else -> symbol.toString()
                        }
                        drawLabel(text, center + Offset(0f, 30.dp.toPx()))
                    }
                }
                drawNode(root, 0f, 24.dp.toPx(), size.width / zoom)
            }
        }
    }
}
