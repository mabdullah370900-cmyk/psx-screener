package com.psx.screener.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psx.screener.data.PsxStock
import com.psx.screener.data.ScreenerFilter
import com.psx.screener.data.SortOption
import com.psx.screener.ui.components.StockListCard
import com.psx.screener.ui.theme.BgDark
import com.psx.screener.ui.theme.CardBg
import com.psx.screener.ui.theme.CardBorder
import com.psx.screener.ui.theme.Emerald
import com.psx.screener.ui.theme.EmeraldDim
import com.psx.screener.ui.theme.SkyBlue
import com.psx.screener.ui.theme.TextPrimary
import com.psx.screener.ui.theme.TextSecondary

@Composable
fun ScreenerScreen(
    stocks: List<PsxStock>,
    searchQuery: String,
    selectedFilter: ScreenerFilter,
    selectedSector: String,
    allSectors: List<String>,
    sortOption: SortOption,
    watchlist: Set<String>,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (ScreenerFilter) -> Unit,
    onSectorSelect: (String) -> Unit,
    onSortSelect: (SortOption) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onStockClick: (String) -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Smart Screener",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${stocks.size} matching stocks",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Box {
                    OutlinedButton(onClick = { sortMenuExpanded = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort",
                            tint = SkyBlue
                        )
                        Text(
                            text = " ${sortOption.label}",
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSortSelect(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search symbol, company, or sector (e.g. MEBL)", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    focusedBorderColor = Emerald,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ScreenerFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(filter.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDim,
                            selectedLabelColor = Emerald,
                            containerColor = CardBg,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allSectors) { sector ->
                    FilterChip(
                        selected = selectedSector == sector,
                        onClick = { onSectorSelect(sector) },
                        label = { Text(sector, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyBlue.copy(alpha = 0.2f),
                            selectedLabelColor = SkyBlue,
                            containerColor = CardBg,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        if (stocks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No stocks match these filters. Try resetting to 'All'.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(stocks, key = { it.symbol }) { stock ->
                    StockListCard(
                        stock = stock,
                        isWatchlisted = stock.symbol in watchlist,
                        onToggleWatchlist = { onToggleWatchlist(stock.symbol) },
                        onClick = { onStockClick(stock.symbol) }
                    )
                }
            }
        }
    }
}
