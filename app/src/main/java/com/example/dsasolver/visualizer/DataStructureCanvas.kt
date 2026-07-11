package com.example.dsasolver.visualizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DataStructureCanvas(
    nodes: List<VisualNode>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
    complexityLabel: String = ""
) {
    val textMeasurer = rememberTextMeasurer()
    val nodeSize = Size(180f, 120f)
    val cornerRadius = CornerRadius(16f, 16f)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            nodes.forEachIndexed { index, node ->
                val isCurrent = index == currentIndex
                val boxColor = if (isCurrent) Color(0xFF4CAF50) else node.color
                
                // Draw Memory Address (The "Physical" layer)
                val addrLayout = textMeasurer.measure(
                    text = node.memoryAddress,
                    style = TextStyle(color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                )
                drawText(addrLayout, topLeft = Offset(node.position.x, node.position.y - 25f))

                // Draw the node box (The "Logical" layer)
                drawRoundRect(
                    color = boxColor.copy(alpha = 0.1f),
                    topLeft = node.position,
                    size = nodeSize,
                    cornerRadius = cornerRadius
                )
                drawRoundRect(
                    color = boxColor,
                    topLeft = node.position,
                    size = nodeSize,
                    cornerRadius = cornerRadius,
                    style = Stroke(width = if (isCurrent) 6f else 3f)
                )

                // Draw the value text
                val textLayoutResult = textMeasurer.measure(
                    text = node.value,
                    style = TextStyle(color = Color.DarkGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                )
                
                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(
                        node.position.x + (nodeSize.width - textLayoutResult.size.width) / 2,
                        node.position.y + (nodeSize.height - textLayoutResult.size.height) / 2
                    )
                )

                // Draw pointer connection (The "Relationship" layer)
                if (index < nodes.size - 1) {
                    val nextNode = nodes[index + 1]
                    val start = Offset(node.position.x + nodeSize.width, node.position.y + nodeSize.height / 2)
                    val end = Offset(nextNode.position.x, nextNode.position.y + nodeSize.height / 2)
                    
                    drawLine(
                        color = Color.LightGray,
                        start = start,
                        end = end,
                        strokeWidth = 2f
                    )
                }
            }
        }

        // Complexity Gauge (Unique feature: Live Complexity feedback)
        if (complexityLabel.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Time Complexity", style = MaterialTheme.typography.labelSmall)
                    Text(complexityLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
