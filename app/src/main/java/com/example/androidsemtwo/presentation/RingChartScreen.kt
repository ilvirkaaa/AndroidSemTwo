package com.example.androidsemtwo.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

@Immutable
data class RingChartSector(
    val value: Int,
    val color: Color,
)

@Composable
fun RingChartScreen(
    onBack: () -> Unit,
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val ringValues = remember { listOf(52, 60, 70, 80, 38) }
    val ringColors = remember {
        listOf(
            Color(0xFF8DDC12),
            Color(0xFF22C8C8),
            Color(0xFF507C78),
            Color(0xFF2196D9),
            Color(0xFF0D4779),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("Назад")
            }
            Text(
                text = "Круговая диаграмма",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "CustomView №3",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Нажмите на любое кольцо, чтобы выделить сектор и увидеть его процент справа.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        RingProgressChart(
            values = ringValues,
            colors = ringColors,
            selectedIndex = selectedIndex,
            onSectorSelected = { selectedIndex = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

@Composable
private fun RingProgressChart(
    values: List<Int>,
    colors: List<Color>,
    selectedIndex: Int,
    onSectorSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val validSectors = remember(values, colors) {
        buildSectors(values = values, colors = colors)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(validSectors) {
                        detectTapGestures { tapOffset ->
                            hitTestRing(
                                tapOffset = tapOffset,
                                canvasSize = size,
                                sectors = validSectors,
                            )?.let(onSectorSelected)
                        }
                    },
            ) {
                val ringMetrics = RingMetrics(
                    canvasSize = size,
                    ringCount = validSectors.size,
                )

                validSectors.forEachIndexed { index, sector ->
                    val isSelected = index == selectedIndex
                    val radius = ringMetrics.radiusFor(index)
                    val topLeft = Offset(
                        x = ringMetrics.center.x - radius,
                        y = ringMetrics.center.y - radius,
                    )
                    val arcSize = Size(radius * 2f, radius * 2f)
                    val strokeWidth = if (isSelected) {
                        ringMetrics.strokeWidth * 1.14f
                    } else {
                        ringMetrics.strokeWidth
                    }

                    drawArc(
                        color = sector.color.copy(alpha = 0.14f),
                        startAngle = START_ANGLE_DEGREES,
                        sweepAngle = FULL_CIRCLE_DEGREES,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = ringMetrics.strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = sector.color.copy(
                            alpha = if (isSelected) 1f else 0.48f,
                        ),
                        startAngle = START_ANGLE_DEGREES,
                        sweepAngle = sector.value.toSweepAngle(),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.width(82.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            validSectors.forEachIndexed { index, sector ->
                val isSelected = index == selectedIndex
                Text(
                    text = "${sector.value}%",
                    color = sector.color.copy(alpha = if (isSelected) 1f else 0.38f),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

private fun buildSectors(
    values: List<Int>,
    colors: List<Color>,
): List<RingChartSector> {
    require(values.size == colors.size) {
        "Values and colors should have the same size."
    }
    require(values.size in MIN_SECTORS..MAX_SECTORS) {
        "Ring chart should contain from $MIN_SECTORS to $MAX_SECTORS sectors."
    }
    require(values.all { it in MIN_VALUE..MAX_VALUE }) {
        "Sector values should be in $MIN_VALUE..$MAX_VALUE range."
    }
    require(colors.distinct().size == colors.size) {
        "Sector colors should be unique."
    }
    return values.zip(colors) { value, color ->
        RingChartSector(value = value, color = color)
    }
}

private fun hitTestRing(
    tapOffset: Offset,
    canvasSize: IntSize,
    sectors: List<RingChartSector>,
): Int? {
    val ringMetrics = RingMetrics(
        canvasSize = Size(canvasSize.width.toFloat(), canvasSize.height.toFloat()),
        ringCount = sectors.size,
    )
    val distance = hypot(
        x = (tapOffset.x - ringMetrics.center.x).toDouble(),
        y = (tapOffset.y - ringMetrics.center.y).toDouble(),
    ).toFloat()
    val angleFromBottom = tapOffset.angleFromBottomClockwise(ringMetrics.center)

    return sectors.indices.firstOrNull { index ->
        val radius = ringMetrics.radiusFor(index)
        val halfStroke = ringMetrics.strokeWidth * 0.72f
        val isInsideRing = distance in (radius - halfStroke)..(radius + halfStroke)
        val isInsideSector = angleFromBottom <= sectors[index].value.toSweepAngle()
        isInsideRing && isInsideSector
    }
}

private data class RingMetrics(
    val canvasSize: Size,
    val ringCount: Int,
) {
    val minDimension: Float = minOf(canvasSize.width, canvasSize.height)
    val center: Offset = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
    private val outerRadius: Float = minDimension * 0.44f
    private val innerRadius: Float = minDimension * 0.18f
    private val ringGap: Float = minDimension * 0.018f
    val strokeWidth: Float =
        (outerRadius - innerRadius - ringGap * (ringCount - 1)) / ringCount

    fun radiusFor(index: Int): Float =
        outerRadius - index * (strokeWidth + ringGap)
}

private fun Offset.angleFromBottomClockwise(center: Offset): Float {
    val angleFromRight = atan2(
        y = (y - center.y).toDouble(),
        x = (x - center.x).toDouble(),
    ).toDegrees()
    return (angleFromRight - START_ANGLE_DEGREES + FULL_CIRCLE_DEGREES) % FULL_CIRCLE_DEGREES
}

private fun Double.toDegrees(): Float =
    (this * 180f / PI).toFloat()

private fun Int.toSweepAngle(): Float =
    FULL_CIRCLE_DEGREES * this / MAX_VALUE

private const val MIN_SECTORS = 2
private const val MAX_SECTORS = 7
private const val MIN_VALUE = 1
private const val MAX_VALUE = 100
private const val START_ANGLE_DEGREES = 90f
private const val FULL_CIRCLE_DEGREES = 360f
