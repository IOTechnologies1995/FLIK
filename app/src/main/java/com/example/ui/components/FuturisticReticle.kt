package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalGrey
import com.example.ui.theme.PureWhite

@Composable
fun FuturisticCornerReticle(
    modifier: Modifier = Modifier,
    color: Color = ElectricCyan,
    bracketLength: Dp = 14.dp,
    strokeWidth: Dp = 2.dp,
) {
    Canvas(modifier = modifier) {
        val len = bracketLength.toPx()
        val stroke = strokeWidth.toPx()
        val w = size.width
        val h = size.height

        // Top-left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), stroke, cap = StrokeCap.Square)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), stroke, cap = StrokeCap.Square)

        // Top-right
        drawLine(color, Offset(w - len, 0f), Offset(w, 0f), stroke, cap = StrokeCap.Square)
        drawLine(color, Offset(w, 0f), Offset(w, len), stroke, cap = StrokeCap.Square)

        // Bottom-left
        drawLine(color, Offset(0f, h), Offset(len, h), stroke, cap = StrokeCap.Square)
        drawLine(color, Offset(0f, h - len), Offset(0f, h), stroke, cap = StrokeCap.Square)

        // Bottom-right
        drawLine(color, Offset(w - len, h), Offset(w, h), stroke, cap = StrokeCap.Square)
        drawLine(color, Offset(w, h - len), Offset(w, h), stroke, cap = StrokeCap.Square)
    }
}

@Composable
fun TelemetryChip(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (highlighted) ElectricCyan.copy(alpha = 0.14f) else CarbonSurface.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                color = if (highlighted) ElectricCyan.copy(alpha = 0.7f) else GunmetalGrey,
                shape = shape,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) ElectricCyan else PureWhite,
            maxLines = 1,
        )
    }
}
