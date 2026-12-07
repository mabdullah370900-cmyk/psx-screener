package com.psx.screener.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psx.screener.data.PsxStock
import com.psx.screener.ui.theme.Amber
import com.psx.screener.ui.theme.CardBg
import com.psx.screener.ui.theme.CardBorder
import com.psx.screener.ui.theme.Emerald
import com.psx.screener.ui.theme.EmeraldDim
import com.psx.screener.ui.theme.Rose
import com.psx.screener.ui.theme.RoseDim
import com.psx.screener.ui.theme.SkyBlue
import com.psx.screener.ui.theme.TextPrimary
import com.psx.screener.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

fun formatPrice(value: Double): String = String.format(Locale.US, "%,.2f", value)

fun formatSignedPercent(value: Double): String {
    val sign = if (value >= 0) "+" else ""
    return String.format(Locale.US, "%s%.2f%%", sign, value)
}

fun formatVolume(volume: Long): String = when {
    volume >= 1_000_000 -> String.format(Locale.US, "%.2fM", volume / 1_000_000.0)
    volume >= 1_000 -> String.format(Locale.US, "%.1fK", volume / 1_000.0)
    else -> volume.toString()
}

@Composable
fun SampleDataBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Amber.copy(alpha = 0.12f))
            .border(1.dp, Amber.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "SAMPLE PROTOTYPE DATA",
            color = Amber,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Offline demo quotes & ratios for PSX screening",
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PillBadge(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun MiniSparkline(
    points: List<Double>,
    isBullish: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor = if (isBullish) Emerald else Rose
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val min = points.minOrNull() ?: return@Canvas
        val max = points.maxOrNull() ?: return@Canvas
        val range = (max - min).takeIf { it > 0.0 } ?: 1.0
        val stepX = size.width / (points.size - 1).toFloat()

        val linePath = Path()
        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - (((value - min) / range).toFloat() * size.height * 0.85f) - size.height * 0.075f
            if (index == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
        }
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun PriceHistoryChart(
    points: List<Double>,
    sma50: Double,
    isBullish: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor = if (isBullish) Emerald else Rose
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    val allValues = points + sma50
    val min = allValues.minOrNull() ?: 0.0
    val max = allValues.maxOrNull() ?: 1.0
    val range = (max - min).takeIf { it > 0.0 } ?: 1.0

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val activeLabel = selectedIndex?.let { idx ->
                "Day ${idx + 1}: PKR ${formatPrice(points[idx])}"
            } ?: "30-Day Price Trend (tap chart to inspect)"
            Text(
                text = activeLabel,
                color = if (selectedIndex != null) TextPrimary else TextSecondary,
                fontSize = 12.sp,
                fontWeight = if (selectedIndex != null) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = "SMA50: ${formatPrice(sma50)}",
                color = SkyBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.size > 1) {
                            val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val idx = (ratio * (points.size - 1)).roundToInt()
                            selectedIndex = idx
                        }
                    }
                }
                .padding(12.dp)
        ) {
            if (points.size < 2) return@Canvas
            val stepX = size.width / (points.size - 1).toFloat()

            fun yFor(value: Double): Float {
                return size.height - (((value - min) / range).toFloat() * size.height)
            }

            // SMA 50 dashed reference line
            val smaY = yFor(sma50)
            drawLine(
                color = SkyBlue.copy(alpha = 0.6f),
                start = Offset(0f, smaY),
                end = Offset(size.width, smaY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            val strokePath = Path()
            val fillPath = Path()
            points.forEachIndexed { i, value ->
                val x = i * stepX
                val y = yFor(value)
                if (i == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    strokePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                )
            )
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            selectedIndex?.let { idx ->
                val x = idx * stepX
                val y = yFor(points[idx])
                drawLine(
                    color = TextSecondary.copy(alpha = 0.5f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}

@Composable
fun StockListCard(
    stock: PsxStock,
    isWatchlisted: Boolean,
    onToggleWatchlist: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (stock.isBullish) Emerald else Rose
    val badgeBg = if (stock.isBullish) EmeraldDim else RoseDim

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stock.symbol,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (stock.isKmi30) {
                        Spacer(modifier = Modifier.width(6.dp))
                        PillBadge(
                            text = "KMI-30",
                            textColor = Emerald,
                            backgroundColor = EmeraldDim
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    PillBadge(
                        text = stock.technicalSignal.label,
                        textColor = SkyBlue,
                        backgroundColor = SkyBlue.copy(alpha = 0.14f)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stock.name} • ${stock.sector}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            MiniSparkline(
                points = stock.history30d,
                isBullish = stock.isBullish,
                modifier = Modifier
                    .width(58.dp)
                    .height(28.dp)
                    .padding(horizontal = 4.dp)
            )

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "PKR ${formatPrice(stock.price)}",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                PillBadge(
                    text = formatSignedPercent(stock.changePercent),
                    textColor = accent,
                    backgroundColor = badgeBg
                )
            }

            IconButton(
                onClick = onToggleWatchlist,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = if (isWatchlisted) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Watchlist",
                    tint = if (isWatchlisted) Amber else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MetricMini("P/E", String.format(Locale.US, "%.1f", stock.peRatio))
            MetricMini("Yield", String.format(Locale.US, "%.1f%%", stock.dividendYield))
            MetricMini("RSI(14)", String.format(Locale.US, "%.0f", stock.rsi14))
            MetricMini("Vol", formatVolume(stock.volume))
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "$label ", color = TextSecondary, fontSize = 11.sp)
        Text(text = value, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
