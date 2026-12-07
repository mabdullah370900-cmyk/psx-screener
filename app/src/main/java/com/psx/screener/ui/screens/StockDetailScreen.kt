package com.psx.screener.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psx.screener.data.PsxStock
import com.psx.screener.ui.components.PillBadge
import com.psx.screener.ui.components.PriceHistoryChart
import com.psx.screener.ui.components.formatPrice
import com.psx.screener.ui.components.formatSignedPercent
import com.psx.screener.ui.components.formatVolume
import com.psx.screener.ui.theme.Amber
import com.psx.screener.ui.theme.BgDark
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

@Composable
fun StockDetailScreen(
    stock: PsxStock?,
    isWatchlisted: Boolean,
    onBack: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onAddAlert: (Double, Boolean) -> Unit
) {
    if (stock == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark),
            contentAlignment = Alignment.Center
        ) {
            Text("Stock not found", color = TextSecondary)
        }
        return
    }

    var showAlertDialog by remember { mutableStateOf(false) }
    var investInput by remember { mutableStateOf("100000") }

    val accent = if (stock.isBullish) Emerald else Rose
    val badgeBg = if (stock.isBullish) EmeraldDim else RoseDim

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stock.symbol,
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (stock.isKmi30) {
                            Spacer(modifier = Modifier.width(8.dp))
                            PillBadge("KMI-30", Emerald, EmeraldDim)
                        }
                    }
                    Text(
                        text = "${stock.name} • ${stock.sector}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = { showAlertDialog = true }) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = "Set Alert",
                        tint = SkyBlue
                    )
                }
                IconButton(onClick = onToggleWatchlist) {
                    Icon(
                        imageVector = if (isWatchlisted) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Watchlist",
                        tint = if (isWatchlisted) Amber else TextSecondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "PKR ${formatPrice(stock.price)}",
                        color = TextPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val sign = if (stock.change >= 0) "+" else ""
                        PillBadge(
                            text = "$sign${formatPrice(stock.change)} (${formatSignedPercent(stock.changePercent)})",
                            textColor = accent,
                            backgroundColor = badgeBg
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Vol: ${formatVolume(stock.volume)}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                PillBadge(
                    text = stock.technicalSignal.label,
                    textColor = SkyBlue,
                    backgroundColor = SkyBlue.copy(alpha = 0.16f)
                )
            }
        }

        item {
            PriceHistoryChart(
                points = stock.history30d,
                sma50 = stock.sma50,
                isBullish = stock.isBullish
            )
        }

        item {
            SectionCard(title = "52-Week Range") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Low: ${formatPrice(stock.week52Low)}", color = Rose, fontSize = 12.sp)
                    Text("High: ${formatPrice(stock.week52High)}", color = Emerald, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { stock.range52WProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Emerald,
                    trackColor = CardBorder
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Current price is at ${(stock.range52WProgress * 100).toInt()}% of 52W span",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        item {
            SectionCard(title = "Technical Analyzer") {
                val rsiColor = when {
                    stock.rsi14 < 35.0 -> Emerald
                    stock.rsi14 > 70.0 -> Rose
                    else -> Amber
                }
                val rsiZone = when {
                    stock.rsi14 < 35.0 -> "Oversold Zone"
                    stock.rsi14 > 70.0 -> "Overbought Zone"
                    else -> "Neutral Momentum"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RSI (14): ${String.format(Locale.US, "%.1f", stock.rsi14)}",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(text = rsiZone, color = rsiColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (stock.rsi14 / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = rsiColor,
                    trackColor = CardBorder
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MovingAvgPill("SMA 50", stock.sma50, stock.isAboveSma50)
                    MovingAvgPill("SMA 200", stock.sma200, stock.isAboveSma200)
                }
            }
        }

        item {
            SectionCard(title = "Fundamental Ratios") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricBox("P/E Ratio", String.format(Locale.US, "%.2f", stock.peRatio), Modifier.weight(1f))
                        MetricBox("P/B Ratio", String.format(Locale.US, "%.2f", stock.pbRatio), Modifier.weight(1f))
                        MetricBox("EPS (PKR)", formatPrice(stock.eps), Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricBox("Div Yield", String.format(Locale.US, "%.1f%%", stock.dividendYield), Modifier.weight(1f))
                        MetricBox("ROE", String.format(Locale.US, "%.1f%%", stock.roePercent), Modifier.weight(1f))
                        MetricBox("Mkt Cap", "Rs ${String.format(Locale.US, "%.1fB", stock.marketCapBillion)}", Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            val amount = investInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val estShares = if (stock.price > 0) (amount / stock.price).toInt() else 0
            val estAnnualDiv = (estShares * stock.price) * (stock.dividendYield / 100.0)

            SectionCard(title = "Quick Investment & Dividend Estimator") {
                OutlinedTextField(
                    value = investInput,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 10) {
                            investInput = input
                        }
                    },
                    label = { Text("Investment Amount (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Approx. Shares", color = TextSecondary, fontSize = 11.sp)
                        Text("$estShares shares", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Est. Yearly Dividend", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            text = "PKR ${formatPrice(estAnnualDiv)}",
                            color = Emerald,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showAlertDialog) {
        SetAlertDialog(
            stock = stock,
            onDismiss = { showAlertDialog = false },
            onSave = { target, above ->
                onAddAlert(target, above)
                showAlertDialog = false
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun MovingAvgPill(label: String, value: Double, isAbove: Boolean) {
    val status = if (isAbove) "Above" else "Below"
    val color = if (isAbove) Emerald else Rose
    val bg = if (isAbove) EmeraldDim else RoseDim
    Column {
        Text("$label: ${formatPrice(value)}", color = TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        PillBadge("Price $status $label", color, bg)
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgDark)
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SetAlertDialog(
    stock: PsxStock,
    onDismiss: () -> Unit,
    onSave: (Double, Boolean) -> Unit
) {
    var priceText by remember { mutableStateOf(String.format(Locale.US, "%.2f", stock.price)) }
    var triggerAbove by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Price Alert (${stock.symbol})") },
        text = {
            Column {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Target Price (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = triggerAbove,
                        onClick = { triggerAbove = true },
                        label = { Text("Above Target") }
                    )
                    FilterChip(
                        selected = !triggerAbove,
                        onClick = { triggerAbove = false },
                        label = { Text("Below Target") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = priceText.toDoubleOrNull()
                    if (target != null && target > 0) {
                        onSave(target, triggerAbove)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Text("Save Alert")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
