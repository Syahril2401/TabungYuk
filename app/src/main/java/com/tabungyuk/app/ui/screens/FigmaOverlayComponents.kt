package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal const val FIGMA_STATUS_BAR_HEIGHT = 24f
internal const val FIGMA_BOTTOM_SAFE_HEIGHT = 24f
internal const val FIGMA_BOTTOM_BAR_CROP = 36f

internal val FigmaInk = Color(0xFF07152E)
internal val FigmaMuted = Color(0xFF77869A)
internal val FigmaBg = Color(0xFFF3F7FF)
internal val FigmaCardBlue = Color(0xFFDCEBFF)
internal val FigmaPrimary = Color(0xFF76B5F3)
internal val FigmaPrimaryDark = Color(0xFF17345A)
internal val FigmaBorder = Color(0xFFE4ECF7)
internal val FigmaGreen = Color(0xFF43A889)
internal val FigmaAmber = Color(0xFFF0B35D)
internal val FigmaRed = Color(0xFFE86D72)

@Composable
internal fun FigmaSurfaceCard(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    sx: Dp,
    sy: Dp,
    background: Color = Color.White,
    borderColor: Color? = null,
    cornerRadiusDp: Float = 18f,
    paddingHorizontal: Float = 16f,
    paddingVertical: Float = 12f,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape((cornerRadiusDp * sx.value).dp)
    var mod = Modifier
        .offset(sx * x, sy * (y - FIGMA_STATUS_BAR_HEIGHT))
        .size(sx * width, sy * height)
        .clip(shape)
        .background(background)
    if (borderColor != null) {
        mod = mod.border((1.5f * sx.value).dp, borderColor, shape)
    }
    if (onClick != null) {
        mod = mod.clickable(onClick = onClick)
    }
    Box(
        modifier = mod.padding(
            horizontal = (paddingHorizontal * sx.value).dp,
            vertical = (paddingVertical * sy.value).dp
        )
    ) {
        content()
    }
}

@Composable
internal fun FigmaField(
    value: String,
    onValueChange: (String) -> Unit,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    sx: Dp,
    sy: Dp,
    fontSize: Float,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null
) {
    val shape = RoundedCornerShape(16.dp * sx.value)
    Box(
        Modifier
            .offset(sx * x, sy * (y - FIGMA_STATUS_BAR_HEIGHT))
            .size(sx * width, sy * height)
            .clip(shape)
            .background(Color.White)
            .border(1.dp * sx.value, FigmaBorder, shape)
            .padding(horizontal = 16.dp * sx.value),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!prefix.isNullOrEmpty() && value.isNotEmpty()) {
                Text(
                    text = prefix,
                    fontSize = fontSize.sp,
                    color = FigmaInk,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.width(4.dp))
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                textStyle = TextStyle(
                    fontSize = fontSize.sp,
                    color = FigmaInk,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { field ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = fontSize.sp,
                            color = Color(0xFF7B8798),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    field()
                }
            )
        }
    }
}

@Composable
internal fun FigmaTap(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    sx: Dp,
    sy: Dp,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .offset(sx * x, sy * (y - FIGMA_STATUS_BAR_HEIGHT))
            .size(sx * width, sy * height)
            .clickable(onClick = onClick)
    )
}

/** Menimpa nilai contoh di SVG dengan nilai aktif tanpa mengubah bentuk field Figma. */
@Composable
internal fun FigmaValue(
    text: String,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    sx: Dp,
    sy: Dp,
    fontSize: Float,
    background: Color = Color.White,
    color: Color = FigmaInk,
    fontWeight: FontWeight = FontWeight.Medium
) {
    Box(
        Modifier
            .offset(sx * x, sy * (y - FIGMA_STATUS_BAR_HEIGHT))
            .size(sx * width, sy * height)
            .background(background),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontSize = fontSize.sp,
            color = color,
            fontWeight = fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun FigmaWeeklyChart(
    values: List<Long>,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    sx: Dp,
    sy: Dp
) {
    Box(
        Modifier
            .offset(sx * x, sy * (y - FIGMA_STATUS_BAR_HEIGHT))
            .size(sx * width, sy * height)
            .background(Color.White)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (values.size < 2) return@Canvas
            val max = values.maxOrNull() ?: 0L
            val margin = size.height * .14f
            if (max <= 0L) {
                val baseY = size.height - margin
                drawLine(
                    color = FigmaBorder,
                    start = Offset(0f, baseY),
                    end = Offset(size.width, baseY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                return@Canvas
            }
            val points = values.mapIndexed { index, value ->
                val px = size.width * index / values.lastIndex
                val py = size.height - margin - (value / max.toFloat()) * (size.height - 2 * margin)
                Offset(px, py)
            }
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (index in 1 until points.size) {
                    val previous = points[index - 1]
                    val next = points[index]
                    val middleX = (previous.x + next.x) / 2f
                    cubicTo(middleX, previous.y, middleX, next.y, next.x, next.y)
                }
            }
            drawPath(
                path = path,
                color = FigmaPrimary,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            points.forEach { pt ->
                drawCircle(color = FigmaPrimary, radius = 3.dp.toPx(), center = pt)
            }
        }
    }
}

@Composable
internal fun FigmaProgress(
    progress: Float,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    sx: Dp,
    sy: Dp
) {
    Canvas(
        Modifier
            .offset(sx * x, sy * (y - FIGMA_STATUS_BAR_HEIGHT))
            .size(sx * width, sy * height)
    ) {
        drawRect(Color.White)
        val barHeight = size.height * .55f
        val top = (size.height - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2f)
        drawRoundRect(
            color = FigmaBg,
            topLeft = Offset(0f, top),
            size = Size(size.width, barHeight),
            cornerRadius = radius
        )
        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0f) {
            drawRoundRect(
                color = FigmaPrimary,
                topLeft = Offset(0f, top),
                size = Size(size.width * clamped, barHeight),
                cornerRadius = radius
            )
        }
    }
}

@Composable
internal fun FigmaCategoryProgressRow(
    label: String,
    rightText: String,
    progress: Float,
    barColor: Color,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = FigmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = rightText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = FigmaMuted,
                maxLines = 1
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = FigmaBg
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = barColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
