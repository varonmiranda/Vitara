package com.example.ui.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewRhythmTab(
    modifier: Modifier = Modifier,
) {
    var selectedRange by remember { mutableStateOf(TrendRange.SEVEN_DAYS) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Intermediate chronotype · 8:30 AM–11:15 PM",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Rhythm",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // 7D / 30D / 90D range selector
        item(key = "range_selector") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TrendRange.entries.forEachIndexed { idx, range ->
                    SegmentedButton(
                        selected = selectedRange == range,
                        onClick = { selectedRange = range },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = TrendRange.entries.size,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rhythm_range_${range.label}"),
                    ) {
                        Text(
                            text = "${range.label}",
                            style = MaterialTheme.typography.labelLarge.tabular(),
                        )
                    }
                }
            }
        }

        // Apple Health-inspired summary cards
        items(VitaraPreviewData.rhythmMetrics, key = { it.id }) { metric ->
            val points = metric.seriesByRange[selectedRange].orEmpty()
            RhythmMetricCard(
                metric = metric,
                points = points,
                rangeLabel = "${selectedRange.days}-day window",
            )
        }

        item(key = "disclaimer") {
            Text(
                text = "Sample preview trends illustrate the Apple Health-inspired layout. Connect Supabase to track your real history.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun RhythmMetricCard(
    metric: RhythmMetricCardData,
    points: List<Float>,
    rangeLabel: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rhythm_card_${metric.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = metric.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = rangeLabel,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = metric.value,
                        style = MaterialTheme.typography.headlineMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = metric.unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = metric.trendLabel,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                        )
                    }
                }
            }

            // Clean Deep Forest Green chart (bar or smooth sparkline)
            if (points.size >= 2) {
                if (metric.barMode) {
                    VitaraBarChart(
                        points = points,
                        barColor = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                    )
                } else {
                    VitaraSparklineChart(
                        points = points,
                        lineColor = MaterialTheme.colorScheme.primary,
                        fillColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        gridColor = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                    )
                }
            }

            // Plain-language reference context directly beside data
            Text(
                text = metric.referenceContext,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun VitaraBarChart(
    points: List<Float>,
    barColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val maxVal = (points.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val minVal = (points.minOrNull() ?: 0f) * 0.65f
    val span = (maxVal - minVal).coerceAtLeast(0.1f)

    Canvas(modifier = modifier.padding(top = 6.dp, bottom = 2.dp)) {
        val count = points.size
        val gap = 10.dp.toPx()
        val totalGap = gap * (count - 1)
        val barWidth = ((size.width - totalGap) / count).coerceAtLeast(6f)
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        points.forEachIndexed { index, value ->
            val normalized = ((value - minVal) / span).coerceIn(0.18f, 1f)
            val left = index * (barWidth + gap)
            val barHeight = size.height * normalized
            val top = size.height - barHeight

            drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, 0f),
                size = Size(barWidth, size.height),
                cornerRadius = corner,
            )
            drawRoundRect(
                color = if (index == count - 1) barColor else barColor.copy(alpha = 0.68f),
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
private fun VitaraSparklineChart(
    points: List<Float>,
    lineColor: Color,
    fillColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier,
) {
    val maxVal = (points.maxOrNull() ?: 1f)
    val minVal = (points.minOrNull() ?: 0f)
    val span = (maxVal - minVal).coerceAtLeast(0.1f)

    Canvas(modifier = modifier.padding(top = 8.dp, bottom = 4.dp)) {
        // Subtle reference baseline
        drawLine(
            color = gridColor,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = gridColor.copy(alpha = 0.6f),
            start = Offset(0f, size.height * 0.5f),
            end = Offset(size.width, size.height * 0.5f),
            strokeWidth = 1.dp.toPx(),
        )

        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
        val coords = points.mapIndexed { idx, value ->
            val norm = (value - minVal) / span
            val x = idx * stepX
            val y = size.height - (norm * (size.height - 10f)) - 5f
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }

        val areaPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(path = areaPath, color = fillColor)
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Quiet terminal point marker
        val last = coords.last()
        drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = last)
    }
}
