package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun glassmorphicBackground(
    alpha: Float = 0.65f
): Color {
    val isDark = isSystemInDarkTheme()
    return if (isDark) {
        Color(0xFF1C1C1E).copy(alpha = alpha) // VelvetSurface aligned
    } else {
        Color.White.copy(alpha = alpha)
    }
}

@Composable
fun glassmorphicBorderColor(): Color {
    val isDark = isSystemInDarkTheme()
    return if (isDark) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color.White.copy(alpha = 0.70f)
    }
}

fun Modifier.glassmorphic(
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color,
    borderColor: Color,
    elevation: Dp = 10.dp
): Modifier {
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.06f),
            spotColor = Color.Black.copy(alpha = 0.12f)
        )
        .background(
            color = backgroundColor,
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    borderColor,
                    borderColor.copy(alpha = 0.15f)
                )
            ),
            shape = shape
        )
}
