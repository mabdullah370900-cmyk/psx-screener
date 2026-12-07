package com.psx.screener.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.psx.screener.data.IndexSummary
import com.psx.screener.data.PriceAlert
import com.psx.screener.data.PsxRepository
import com.psx.screener.data.PsxStock
import com.psx.screener.data.ScreenerFilter
import com.psx.screener.data.SectorSummary
import com.psx.screener.data.SortOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class PsxViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("psx_screener_prefs", Context.MODE_PRIVATE)

    val indices: List<IndexSummary> = PsxRepository.sampleIndices
    val allStocks: List<PsxStock> = PsxRepository.sampleStocks
    val allSectors: List<String> = listOf("All") + allStocks.map { it.sector }.distinct().sorted()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilter = MutableStateFlow(ScreenerFilter.ALL)
    val selectedFilter: StateFlow<ScreenerFilter> = _selectedFilter

    private val _selectedSector = MutableStateFlow("All")
    val selectedSector: StateFlow<String> = _selectedSector

    private val _sortOption = MutableStateFlow(SortOption.CHANGE_DESC)
    val sortOption: StateFlow<SortOption> = _sortOption

    private val _watchlist = MutableStateFlow(loadWatchlist())
    val watchlist: StateFlow<Set<String>> = _watchlist

    private val _alerts = MutableStateFlow(loadAlerts())
    val alerts: StateFlow<List<PriceAlert>> = _alerts

    val sectorSummaries: List<SectorSummary> = allStocks
        .groupBy { it.sector }
        .map { (sector, stocks) ->
            val avgChange = stocks.map { it.changePercent }.average()
            val leader = stocks.maxByOrNull { it.changePercent }?.symbol ?: ""
            SectorSummary(sector, stocks.size, avgChange, leader)
        }
        .sortedByDescending { it.avgChangePercent }

    val filteredStocks: StateFlow<List<PsxStock>> = combine(
        _searchQuery,
        _selectedFilter,
        _selectedSector,
        _sortOption
    ) { query, filter, sector, sort ->
        val trimmed = query.trim().lowercase()
        val filtered = allStocks.filter { stock ->
            val matchesQuery = trimmed.isEmpty() ||
                stock.symbol.lowercase().contains(trimmed) ||
                stock.name.lowercase().contains(trimmed) ||
                stock.sector.lowercase().contains(trimmed)
            val matchesSector = sector == "All" || stock.sector == sector
            val matchesFilter = when (filter) {
                ScreenerFilter.ALL -> true
                ScreenerFilter.KMI30 -> stock.isKmi30
                ScreenerFilter.LOW_PE -> stock.peRatio > 0 && stock.peRatio < 8.0
                ScreenerFilter.HIGH_YIELD -> stock.dividendYield > 8.0
                ScreenerFilter.OVERSOLD_RSI -> stock.rsi14 < 35.0
                ScreenerFilter.ABOVE_SMA50 -> stock.isAboveSma50
                ScreenerFilter.NEAR_52W_LOW -> stock.isNear52WLow
            }
            matchesQuery && matchesSector && matchesFilter
        }
        when (sort) {
            SortOption.CHANGE_DESC -> filtered.sortedByDescending { it.changePercent }
            SortOption.PE_ASC -> filtered.sortedBy { it.peRatio }
            SortOption.YIELD_DESC -> filtered.sortedByDescending { it.dividendYield }
            SortOption.RSI_ASC -> filtered.sortedBy { it.rsi14 }
            SortOption.VOLUME_DESC -> filtered.sortedByDescending { it.volume }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allStocks)

    fun onSearchChange(value: String) {
        _searchQuery.value = value
    }

    fun onFilterSelect(filter: ScreenerFilter) {
        _selectedFilter.value = filter
    }

    fun onSectorSelect(sector: String) {
        _selectedSector.value = sector
    }

    fun onSortSelect(sort: SortOption) {
        _sortOption.value = sort
    }

    fun getStock(symbol: String): PsxStock? = allStocks.find { it.symbol == symbol }

    fun toggleWatchlist(symbol: String) {
        val updated = _watchlist.value.toMutableSet()
        if (!updated.add(symbol)) {
            updated.remove(symbol)
        }
        _watchlist.value = updated
        prefs.edit().putStringSet(KEY_WATCHLIST, updated).apply()
    }

    fun addAlert(symbol: String, targetPrice: Double, triggerAbove: Boolean) {
        val cleaned = _alerts.value.filterNot {
            it.symbol == symbol && it.targetPrice == targetPrice && it.triggerAbove == triggerAbove
        }
        val updated = cleaned + PriceAlert(symbol, targetPrice, triggerAbove)
        _alerts.value = updated
        saveAlerts(updated)
    }

    fun removeAlert(alert: PriceAlert) {
        val updated = _alerts.value.filterNot { it == alert }
        _alerts.value = updated
        saveAlerts(updated)
    }

    private fun loadWatchlist(): Set<String> {
        return prefs.getStringSet(KEY_WATCHLIST, null)?.toSet() ?: DEFAULT_WATCHLIST
    }

    private fun loadAlerts(): List<PriceAlert> {
        val raw = prefs.getStringSet(KEY_ALERTS, null) ?: return DEFAULT_ALERTS
        return raw.mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 3) {
                val price = parts[1].toDoubleOrNull() ?: return@mapNotNull null
                val above = parts[2].toBooleanStrictOrNull() ?: return@mapNotNull null
                PriceAlert(parts[0], price, above)
            } else null
        }.sortedBy { it.symbol }
    }

    private fun saveAlerts(alerts: List<PriceAlert>) {
        val serialized = alerts.map { "${it.symbol}|${it.targetPrice}|${it.triggerAbove}" }.toSet()
        prefs.edit().putStringSet(KEY_ALERTS, serialized).apply()
    }

    companion object {
        private const val KEY_WATCHLIST = "watchlist_symbols"
        private const val KEY_ALERTS = "price_alerts"
        private val DEFAULT_WATCHLIST = setOf("MEBL", "OGDC", "SYS", "HUBC")
        private val DEFAULT_ALERTS = listOf(
            PriceAlert("HUBC", 110.0, triggerAbove = false),
            PriceAlert("MEBL", 250.0, triggerAbove = true)
        )
    }
}
