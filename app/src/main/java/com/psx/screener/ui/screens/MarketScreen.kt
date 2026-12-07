package com.psx.screener.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psx.screener.data.IndexSummary
import com.psx.screener.data.PsxStock
import com.psx.screener.data.SectorSummary
import com.psx.screener.ui.components.PillBadge
import com.psx.screener.ui.components.SampleDataBanner
import com.psx.screener.ui.components.formatPrice
import com.psx.screener.ui.components.formatSignedPercent
import com.psx.screener.ui.components.formatVolume
import com.psx.screener.ui.theme.BgDark
import com.psx.screener.ui.theme.CardBg
import com.psx.screener.ui.theme.CardBorder
import com.psx.screener.ui.theme.Emerald
import com.psx.screener.ui.theme.EmeraldDim
import com.psx.screener.ui.theme.Rose
import com.psx.screener.ui.theme.RoseDim
import com.psx.screener.ui.theme.TextPrimary
import com.psx.screener.ui.theme.TextSecondary

private enum class MoverTab(val label: String) {
    GAINERS("Top Gainers"),
    LOSERS("Top Losers"),
    VOLUME("Most Active")
}

@Composable
fun MarketScreen(
    indices: List<IndexSummary>,
    stocks: List<PsxStock>,
    sectorSummaries: List<SectorSummary>,
    onStockClick: (String) -> Unit,
    onSectorClick: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(MoverTab.GAINERS) }

    val movers = remember(stocks, selectedTab) {
        when (selectedTab) {
            MoverTab.GAINERS -> stocks.sortedByDescending { it.changePercent }.take(5)
            MoverTab.LOSERS -> stocks.sortedBy { it.changePercent }.take(5)
            MoverTab.VOLUME -> stocks.sortedByDescending { it.volume }.take(5)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "PSX Pulse",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Market Overview & Sector Heatmap",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                SampleDataBanner()
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(indices) { idx ->
                    val up = idx.changePercent >= 0
                    Column(
                        modifier = Modifier
                            .width(155.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardBg)
                            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = idx.name,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatPrice(idx.points),
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        PillBadge(
                            text = formatSignedPercent(idx.changePercent),
                            textColor = if (up) Emerald else Rose,
                            backgroundColor = if (up) EmeraldDim else RoseDim
                        )
                    }
                }
            }
        }

        item {
            Column {
                Text(
                    text = "Market Movers",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoverTab.entries.forEach { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text(tab.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldDim,
                                selectedLabelColor = Emerald,
                                containerColor = CardBg,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(movers) { stock ->
                        val up = stock.isBullish
                        Column(
                            modifier = Modifier
                                .width(142.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardBg)
                                .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                                .clickable { onStockClick(stock.symbol) }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stock.symbol,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                PillBadge(
                                    text = formatSignedPercent(stock.changePercent),
                                    textColor = if (up) Emerald else Rose,
                                    backgroundColor = if (up) EmeraldDim else RoseDim
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "PKR ${formatPrice(stock.price)}",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Vol: ${formatVolume(stock.volume)}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Column {
                Text(
                    text = "Sector Heatmap (Tap to screen)",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                val rows = sectorSummaries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { sector ->
                                SectorHeatmapTile(
                                    summary = sector,
                                    onClick = { onSectorClick(sector.sector) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectorHeatmapTile(
    summary: SectorSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val positive = summary.avgChangePercent >= 0
    val tileBg = if (positive) Emerald.copy(alpha = 0.14f) else Rose.copy(alpha = 0.14f)
    val border = if (positive) Emerald.copy(alpha = 0.45f) else Rose.copy(alpha = 0.45f)
    val accent = if (positive) Emerald else Rose

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tileBg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = summary.sector,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatSignedPercent(summary.avgChangePercent),
                color = accent,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${summary.stockCount} stocks • Top: ${summary.topLeader}",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
