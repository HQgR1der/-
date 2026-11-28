package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSanctuaryColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Minimalist botanical lotus emblem inspired by editorial fine-line prints.
 */
@Composable
fun LotusOrnament(
    modifier: Modifier = Modifier,
    color: Color = LocalSanctuaryColors.current.goldAccent,
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val bottomY = h * 0.82f
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)

        val centerPetal = Path().apply {
            moveTo(cx, bottomY)
            cubicTo(cx - w * 0.16f, h * 0.50f, cx - w * 0.12f, h * 0.20f, cx, h * 0.12f)
            cubicTo(cx + w * 0.12f, h * 0.20f, cx + w * 0.16f, h * 0.50f, cx, bottomY)
        }
        drawPath(centerPetal, color = color, style = stroke)

        val leftPetal = Path().apply {
            moveTo(cx, bottomY)
            cubicTo(cx - w * 0.26f, h * 0.72f, cx - w * 0.42f, h * 0.44f, cx - w * 0.34f, h * 0.26f)
            cubicTo(cx - w * 0.18f, h * 0.34f, cx - w * 0.12f, h * 0.56f, cx, bottomY)
        }
        drawPath(leftPetal, color = color.copy(alpha = 0.8f), style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))

        val rightPetal = Path().apply {
            moveTo(cx, bottomY)
            cubicTo(cx + w * 0.26f, h * 0.72f, cx + w * 0.42f, h * 0.44f, cx + w * 0.34f, h * 0.26f)
            cubicTo(cx + w * 0.18f, h * 0.34f, cx + w * 0.12f, h * 0.56f, cx, bottomY)
        }
        drawPath(rightPetal, color = color.copy(alpha = 0.8f), style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))

        drawLine(
            color = color.copy(alpha = 0.55f),
            start = Offset(cx - w * 0.26f, h * 0.89f),
            end = Offset(cx + w * 0.26f, h * 0.89f),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Subtle fine-line concentric geometric rings for quiet architectural focus.
 */
@Composable
fun MandalaHalo(
    modifier: Modifier = Modifier,
    color: Color = LocalSanctuaryColors.current.hairlineBorder,
    petalCount: Int = 12,
) {
    Canvas(modifier = modifier) {
        val minDim = minOf(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = minDim * 0.46f
        val innerRadius = minDim * 0.34f

        drawCircle(color = color, radius = outerRadius, center = center, style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = color.copy(alpha = color.alpha * 0.75f), radius = innerRadius, center = center, style = Stroke(width = 0.8.dp.toPx()))

        for (i in 0 until petalCount) {
            val angle = (2.0 * PI * i) / petalCount
            val pStart = Offset(
                x = center.x + (innerRadius * cos(angle)).toFloat(),
                y = center.y + (innerRadius * sin(angle)).toFloat(),
            )
            val pEnd = Offset(
                x = center.x + (outerRadius * cos(angle)).toFloat(),
                y = center.y + (outerRadius * sin(angle)).toFloat(),
            )
            drawLine(color = color.copy(alpha = color.alpha * 0.7f), start = pStart, end = pEnd, strokeWidth = 0.8.dp.toPx())
        }
    }
}

@Composable
fun OrnamentalSectionDivider(
    modifier: Modifier = Modifier,
) {
    val borderColor = LocalSanctuaryColors.current.hairlineBorder
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = borderColor,
        )
        LotusOrnament(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .size(18.dp),
            color = LocalSanctuaryColors.current.goldAccent.copy(alpha = 0.75f),
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = borderColor,
        )
    }
}
