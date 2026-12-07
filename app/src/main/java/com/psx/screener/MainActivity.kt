package com.psx.screener

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.psx.screener.ui.PsxViewModel
import com.psx.screener.ui.screens.MarketScreen
import com.psx.screener.ui.screens.ScreenerScreen
import com.psx.screener.ui.screens.StockDetailScreen
import com.psx.screener.ui.screens.WatchlistScreen
import com.psx.screener.ui.theme.BgDark
import com.psx.screener.ui.theme.Emerald
import com.psx.screener.ui.theme.EmeraldDim
import com.psx.screener.ui.theme.PsxScreenerTheme
import com.psx.screener.ui.theme.SurfaceDark
import com.psx.screener.ui.theme.TextSecondary

private sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    data object Market : BottomTab("market", "Market", Icons.Filled.ShowChart)
    data object Screener : BottomTab("screener", "Screener", Icons.Filled.FilterList)
    data object Watchlist : BottomTab("watchlist", "Watchlist", Icons.Filled.Star)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PsxScreenerTheme {
                PsxScreenerApp()
            }
        }
    }
}

@Composable
private fun PsxScreenerApp(vm: PsxViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = listOf(BottomTab.Market, BottomTab.Screener, BottomTab.Watchlist)
    val showBottomBar = tabs.any { it.route == currentRoute }

    val filteredStocks by vm.filteredStocks.collectAsState()
    val searchQuery by vm.searchQuery.collectAsState()
    val selectedFilter by vm.selectedFilter.collectAsState()
    val selectedSector by vm.selectedSector.collectAsState()
    val sortOption by vm.sortOption.collectAsState()
    val watchlist by vm.watchlist.collectAsState()
    val alerts by vm.alerts.collectAsState()

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = SurfaceDark) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Emerald,
                                selectedTextColor = Emerald,
                                indicatorColor = EmeraldDim,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.Market.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.Market.route) {
                MarketScreen(
                    indices = vm.indices,
                    stocks = vm.allStocks,
                    sectorSummaries = vm.sectorSummaries,
                    onStockClick = { symbol -> navController.navigate("detail/$symbol") },
                    onSectorClick = { sector ->
                        vm.onSectorSelect(sector)
                        navigateToTab(BottomTab.Screener.route)
                    }
                )
            }
            composable(BottomTab.Screener.route) {
                ScreenerScreen(
                    stocks = filteredStocks,
                    searchQuery = searchQuery,
                    selectedFilter = selectedFilter,
                    selectedSector = selectedSector,
                    allSectors = vm.allSectors,
                    sortOption = sortOption,
                    watchlist = watchlist,
                    onSearchChange = vm::onSearchChange,
                    onFilterSelect = vm::onFilterSelect,
                    onSectorSelect = vm::onSectorSelect,
                    onSortSelect = vm::onSortSelect,
                    onToggleWatchlist = vm::toggleWatchlist,
                    onStockClick = { symbol -> navController.navigate("detail/$symbol") }
                )
            }
            composable(BottomTab.Watchlist.route) {
                WatchlistScreen(
                    allStocks = vm.allStocks,
                    watchlistSymbols = watchlist,
                    alerts = alerts,
                    onToggleWatchlist = vm::toggleWatchlist,
                    onRemoveAlert = vm::removeAlert,
                    onStockClick = { symbol -> navController.navigate("detail/$symbol") }
                )
            }
            composable(
                route = "detail/{symbol}",
                arguments = listOf(navArgument("symbol") { type = NavType.StringType })
            ) { entry ->
                val symbol = entry.arguments?.getString("symbol") ?: ""
                val stock = vm.getStock(symbol)
                StockDetailScreen(
                    stock = stock,
                    isWatchlisted = symbol in watchlist,
                    onBack = { navController.popBackStack() },
                    onToggleWatchlist = { vm.toggleWatchlist(symbol) },
                    onAddAlert = { target, above -> vm.addAlert(symbol, target, above) }
                )
            }
        }
    }
}
