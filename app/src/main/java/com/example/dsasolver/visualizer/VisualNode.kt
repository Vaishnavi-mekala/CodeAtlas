package com.example.dsasolver.visualizer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/**
 * Represents a single node with engineering-level details like memory address.
 */
data class VisualNode(
    val id: Int,
    val value: String,
    val position: Offset,
    val color: Color = Color.Blue,
    val memoryAddress: String = "0x${(1000..9999).random()}"
)
