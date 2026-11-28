package com.example.ui.screens.chakras

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.domain.model.ChakraDetail
import com.example.ui.theme.LocalSanctuaryColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive vertical chakra diagram with a clean architectural silhouette,
 * fine-line Sushumna/Ida/Pingala pathways, custom chakra emblems, and 48dp+ clickable nodes.
 */
@Composable
fun InteractiveChakraBodyDiagram(
    chakras: List<ChakraDetail>,
    selectedChakraId: String,
    onSelectChakra: (ChakraDetail) -> Unit,
    modifier: Modifier = Modifier,
) {
    val orderedTopDown = chakras.sortedByDescending { it.order } // 7 (crown) -> 1 (root)

    val infiniteTransition = rememberInfiniteTransition(label = "chakra_focus_ring")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    val hairline = LocalSanctuaryColors.current.hairlineBorder
    val outlineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.34f)
    val silhouetteFill = MaterialTheme.colorScheme.surfaceContainerLow
    val nadiColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
    val sushumnaColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f)

    val verticalFractions = mapOf(
        "sahasrara" to 0.08f,
        "ajna" to 0.19f,
        "vishuddha" to 0.33f,
        "anahata" to 0.48f,
        "manipura" to 0.63f,
        "svadhisthana" to 0.77f,
        "muladhara" to 0.89f,
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(412.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 0.8.dp,
                color = hairline,
                shape = RoundedCornerShape(22.dp),
            ),
    ) {
        val boxWidthPx = constraints.maxWidth.toFloat()
        val boxHeightPx = constraints.maxHeight.toFloat()
        val centerX = boxWidthPx * 0.5f

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawMeditativeSilhouette(
                silhouetteFill = silhouetteFill,
                outlineColor = outlineColor,
            )

            val topY = size.height * 0.08f
            val bottomY = size.height * 0.89f

            // Central Sushumna axis
            drawLine(
                color = sushumnaColor,
                start = Offset(size.width * 0.5f, topY),
                end = Offset(size.width * 0.5f, bottomY),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round,
            )

            // Fine-line Ida and Pingala curves
            val idaPath = Path()
            val pingalaPath = Path()
            val steps = 80
            val amplitude = size.width * 0.052f
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val y = bottomY - t * (bottomY - topY)
                val wave = sin(t * 6.0 * PI).toFloat() * amplitude
                val x1 = size.width * 0.5f - wave
                val x2 = size.width * 0.5f + wave
                if (i == 0) {
                    idaPath.moveTo(x1, y)
                    pingalaPath.moveTo(x2, y)
                } else {
                    idaPath.lineTo(x1, y)
                    pingalaPath.lineTo(x2, y)
                }
            }
            drawPath(path = idaPath, color = nadiColor, style = Stroke(width = 1.4f))
            drawPath(path = pingalaPath, color = nadiColor, style = Stroke(width = 1.4f))

            // Clean concentric focus rings behind the selected chakra
            val selectedFrac = verticalFractions[selectedChakraId] ?: 0.5f
            val selectedChakra = orderedTopDown.firstOrNull { it.id == selectedChakraId }
            if (selectedChakra != null) {
                val accent = Color(selectedChakra.colorHex)
                val cy = size.height * selectedFrac
                val center = Offset(size.width * 0.5f, cy)
                drawCircle(
                    color = accent.copy(alpha = 0.08f),
                    radius = 30.dp.toPx() * pulse,
                    center = center,
                )
                drawCircle(
                    color = accent.copy(alpha = 0.45f),
                    radius = 28.dp.toPx() * pulse,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }

        val nodeRadiusPx = with(LocalDensity.current) { 24.dp.toPx() }

        // Interactive chakra nodes & labels
        orderedTopDown.forEach { chakra ->
            val yFrac = verticalFractions[chakra.id] ?: 0.5f
            val yPx = (boxHeightPx * yFrac).roundToInt()
            val isSelected = chakra.id == selectedChakraId
            val accent = Color(chakra.colorHex)
            val isLeftLabel = chakra.order % 2 == 0

            // Center clickable node (minimum 48.dp touch target)
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (centerX - nodeRadiusPx).roundToInt(),
                            y = (yPx - nodeRadiusPx).roundToInt(),
                        )
                    }
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClick = { onSelectChakra(chakra) },
                    )
                    .semantics {
                        contentDescription = "${chakra.nameRu}, ${chakra.transliterationIast}, ${chakra.bijaTranslitIast}"
                    }
                    .testTag("chakra_node_${chakra.id}"),
                contentAlignment = Alignment.Center,
            ) {
                ChakraEmblem(
                    chakra = chakra,
                    size = if (isSelected) 40.dp else 32.dp,
                    isSelected = isSelected,
                )
            }

            // Clean editorial left/right callout pill
            Surface(
                onClick = { onSelectChakra(chakra) },
                color = if (isSelected) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                },
                shadowElevation = if (isSelected) 2.dp else 0.dp,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.3.dp else 0.8.dp,
                    color = if (isSelected) accent else hairline,
                ),
                modifier = Modifier
                    .offset {
                        val labelOffsetX = if (isLeftLabel) {
                            (centerX - nodeRadiusPx - 146.dp.toPx()).roundToInt().coerceAtLeast(10)
                        } else {
                            (centerX + nodeRadiusPx + 8.dp.toPx()).roundToInt()
                        }
                        IntOffset(
                            x = labelOffsetX,
                            y = (yPx - 20.dp.toPx()).roundToInt(),
                        )
                    }
                    .size(width = 136.dp, height = 40.dp)
                    .testTag("chakra_label_${chakra.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chakra.nameRu,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = chakra.transliterationIast,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = if (chakra.hasEstablishedBija) chakra.bijaTranslitIast else "ॐ/—",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawMeditativeSilhouette(
    silhouetteFill: Color,
    outlineColor: Color,
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f

    // Subtle concentric sanctuary background ring
    drawCircle(
        color = outlineColor.copy(alpha = 0.14f),
        radius = w * 0.34f,
        center = Offset(cx, h * 0.46f),
        style = Stroke(width = 1.dp.toPx()),
    )

    // Head
    val headCenterY = h * 0.19f
    val headRx = w * 0.085f
    val headRy = h * 0.068f
    drawOval(
        color = silhouetteFill,
        topLeft = Offset(cx - headRx, headCenterY - headRy),
        size = Size(headRx * 2f, headRy * 2f),
    )
    drawOval(
        color = outlineColor,
        topLeft = Offset(cx - headRx, headCenterY - headRy),
        size = Size(headRx * 2f, headRy * 2f),
        style = Stroke(width = 1.5f),
    )

    // Seated body + arms + crossed lotus legs
    val bodyPath = Path().apply {
        moveTo(cx - w * 0.035f, h * 0.255f)
        lineTo(cx - w * 0.045f, h * 0.295f)
        cubicTo(
            cx - w * 0.15f, h * 0.31f,
            cx - w * 0.20f, h * 0.38f,
            cx - w * 0.23f, h * 0.56f,
        )
        cubicTo(
            cx - w * 0.27f, h * 0.70f,
            cx - w * 0.33f, h * 0.80f,
            cx - w * 0.34f, h * 0.86f,
        )
        cubicTo(
            cx - w * 0.34f, h * 0.94f,
            cx - w * 0.14f, h * 0.95f,
            cx, h * 0.945f,
        )
        cubicTo(
            cx + w * 0.14f, h * 0.95f,
            cx + w * 0.34f, h * 0.94f,
            cx + w * 0.34f, h * 0.86f,
        )
        cubicTo(
            cx + w * 0.33f, h * 0.80f,
            cx + w * 0.27f, h * 0.70f,
            cx + w * 0.23f, h * 0.56f,
        )
        cubicTo(
            cx + w * 0.20f, h * 0.38f,
            cx + w * 0.15f, h * 0.31f,
            cx + w * 0.045f, h * 0.295f,
        )
        lineTo(cx + w * 0.035f, h * 0.255f)
        close()
    }

    drawPath(path = bodyPath, color = silhouetteFill)
    drawPath(path = bodyPath, color = outlineColor, style = Stroke(width = 1.5f, cap = StrokeCap.Round))

    val torsoDetail = Path().apply {
        moveTo(cx - w * 0.12f, h * 0.42f)
        cubicTo(
            cx - w * 0.10f, h * 0.58f,
            cx - w * 0.11f, h * 0.72f,
            cx - w * 0.15f, h * 0.80f,
        )
        moveTo(cx + w * 0.12f, h * 0.42f)
        cubicTo(
            cx + w * 0.10f, h * 0.58f,
            cx + w * 0.11f, h * 0.72f,
            cx + w * 0.15f, h * 0.80f,
        )
    }
    drawPath(path = torsoDetail, color = outlineColor.copy(alpha = 0.45f), style = Stroke(width = 1.2f))
}

/**
 * Custom traditional geometric yantra + petal emblem for each of the 7 chakras.
 */
@Composable
fun ChakraEmblem(
    chakra: ChakraDetail,
    size: Dp,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val accent = Color(chakra.colorHex)
    val surfaceColor = MaterialTheme.colorScheme.surface
    Canvas(modifier = modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f

        drawCircle(
            color = if (isSelected) accent.copy(alpha = 0.16f) else surfaceColor.copy(alpha = 0.96f),
            radius = r,
            center = c,
        )
        drawCircle(
            color = accent,
            radius = r * 0.94f,
            center = c,
            style = Stroke(width = if (isSelected) 2.dp.toPx() else 1.3.dp.toPx()),
        )

        val petalVisualCount = when (chakra.order) {
            1 -> 4
            2 -> 6
            3 -> 10
            4 -> 12
            5 -> 16
            6 -> 2
            else -> 20
        }
        val innerRingR = r * 0.58f
        val petalTipR = r * 0.86f
        for (i in 0 until petalVisualCount) {
            val angle = (2.0 * PI * i / petalVisualCount) - (PI / 2.0)
            val halfSpread = (PI / petalVisualCount).coerceAtMost(0.45)
            val p1 = Offset(
                c.x + innerRingR * cos(angle - halfSpread).toFloat(),
                c.y + innerRingR * sin(angle - halfSpread).toFloat(),
            )
            val tip = Offset(
                c.x + petalTipR * cos(angle).toFloat(),
                c.y + petalTipR * sin(angle).toFloat(),
            )
            val p2 = Offset(
                c.x + innerRingR * cos(angle + halfSpread).toFloat(),
                c.y + innerRingR * sin(angle + halfSpread).toFloat(),
            )
            val petalPath = Path().apply {
                moveTo(p1.x, p1.y)
                quadraticTo(tip.x, tip.y, p2.x, p2.y)
            }
            drawPath(
                path = petalPath,
                color = accent.copy(alpha = 0.78f),
                style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        drawCircle(
            color = accent.copy(alpha = 0.6f),
            radius = innerRingR,
            center = c,
            style = Stroke(width = 0.9.dp.toPx()),
        )

        val yantraR = r * 0.40f
        when (chakra.order) {
            1 -> {
                val sq = yantraR * 0.92f
                drawRect(
                    color = accent,
                    topLeft = Offset(c.x - sq, c.y - sq),
                    size = Size(sq * 2f, sq * 2f),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
            2 -> {
                drawArc(
                    color = accent,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(c.x - yantraR, c.y - yantraR * 0.7f),
                    size = Size(yantraR * 2f, yantraR * 1.8f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            3 -> drawTriangle(c = c, radius = yantraR, pointDown = true, color = accent)
            4 -> {
                drawTriangle(c = c, radius = yantraR, pointDown = false, color = accent)
                drawTriangle(c = c, radius = yantraR, pointDown = true, color = accent)
            }
            5 -> {
                drawCircle(
                    color = accent,
                    radius = yantraR * 0.82f,
                    center = c,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
            6 -> {
                drawTriangle(c = c, radius = yantraR * 0.9f, pointDown = true, color = accent)
                drawCircle(color = accent, radius = r * 0.11f, center = c)
            }
            else -> {
                drawCircle(color = accent.copy(alpha = 0.22f), radius = yantraR, center = c)
                drawCircle(color = accent, radius = r * 0.14f, center = c)
            }
        }
    }
}

private fun DrawScope.drawTriangle(
    c: Offset,
    radius: Float,
    pointDown: Boolean,
    color: Color,
) {
    val startAngle = if (pointDown) PI / 2.0 else -PI / 2.0
    val path = Path().apply {
        for (i in 0..2) {
            val angle = startAngle + i * (2.0 * PI / 3.0)
            val x = c.x + radius * cos(angle).toFloat()
            val y = c.y + radius * sin(angle).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = path, color = color, style = Stroke(width = 1.2.dp.toPx()))
}
