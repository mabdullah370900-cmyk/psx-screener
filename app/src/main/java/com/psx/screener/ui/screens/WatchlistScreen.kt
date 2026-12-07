package com.psx.screener.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psx.screener.data.PriceAlert
import com.psx.screener.data.PsxStock
import com.psx.screener.ui.components.PillBadge
import com.psx.screener.ui.components.StockListCard
import com.psx.screener.ui.components.formatPrice
import com.psx.screener.ui.theme.Amber
import com.psx.screener.ui.theme.BgDark
import com.psx.screener.ui.theme.CardBg
import com.psx.screener.ui.theme.CardBorder
import com.psx.screener.ui.theme.Emerald
import com.psx.screener.ui.theme.EmeraldDim
import com.psx.screener.ui.theme.Rose
import com.psx.screener.ui.theme.SkyBlue
import com.psx.screener.ui.theme.TextPrimary
import com.psx.screener.ui.theme.TextSecondary

@Composable
fun WatchlistScreen(
    allStocks: List<PsxStock>,
    watchlistSymbols: Set<String>,
    alerts: List<PriceAlert>,
    onToggleWatchlist: (String) -> Unit,
    onRemoveAlert: (PriceAlert) -> Unit,
    onStockClick: (String) -> Unit
) {
    val savedStocks = allStocks.filter { it.symbol in watchlistSymbols }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Watchlist & Alerts",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${savedStocks.size} saved stocks • ${alerts.size} price alerts",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        if (savedStocks.isEmpty()) {
            item {
                Text(
                    text = "Tap the star icon on any stock in Screener to add it here.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            items(savedStocks, key = { it.symbol }) { stock ->
                StockListCard(
                    stock = stock,
                    isWatchlisted = true,
                    onToggleWatchlist = { onToggleWatchlist(stock.symbol) },
                    onClick = { onStockClick(stock.symbol) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Target Price Alerts",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (alerts.isEmpty()) {
            item {
                Text(
                    text = "No alerts yet. Open any stock and tap the bell icon to set a target price.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            items(alerts) { alert ->
                val current = allStocks.find { it.symbol == alert.symbol }
                val triggered = current != null && (
                    (alert.triggerAbove && current.price >= alert.targetPrice) ||
                        (!alert.triggerAbove && current.price <= alert.targetPrice)
                    )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                        .clickable { onStockClick(alert.symbol) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = alert.symbol,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            PillBadge(
                                text = if (alert.triggerAbove) ">= ${formatPrice(alert.targetPrice)}" else "<= ${formatPrice(alert.targetPrice)}",
                                textColor = SkyBlue,
                                backgroundColor = SkyBlue.copy(alpha = 0.15f)
                            )
                            if (triggered) {
                                Spacer(modifier = Modifier.width(6.dp))
                                PillBadge("TRIGGERED", Emerald, EmeraldDim)
                            }
                        }
                        current?.let {
                            Text(
                                text = "Current: PKR ${formatPrice(it.price)}",
                                color = if (triggered) Amber else TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    IconButton(onClick = { onRemoveAlert(alert) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Remove alert",
                            tint = Rose
                        )
                    }
                }
            }
        }
    }
}
