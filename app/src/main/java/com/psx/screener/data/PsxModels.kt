package com.psx.screener.data

/**
 * Core stock quote, fundamental, and technical snapshot for a PSX-listed company.
 */
data class PsxStock(
    val symbol: String,
    val name: String,
    val sector: String,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val volume: Long,
    val marketCapBillion: Double,
    val peRatio: Double,
    val pbRatio: Double,
    val eps: Double,
    val dividendYield: Double,
    val roePercent: Double,
    val week52Low: Double,
    val week52High: Double,
    val rsi14: Double,
    val sma50: Double,
    val sma200: Double,
    val isKmi30: Boolean,
    val history30d: List<Double>
) {
    val isBullish: Boolean get() = changePercent >= 0.0
    val isAboveSma50: Boolean get() = price >= sma50
    val isAboveSma200: Boolean get() = price >= sma200

    val range52WProgress: Float
        get() {
            val span = (week52High - week52Low).coerceAtLeast(0.01)
            return ((price - week52Low) / span).toFloat().coerceIn(0f, 1f)
        }

    val isNear52WLow: Boolean get() = range52WProgress <= 0.25f

    val technicalSignal: TechnicalSignal
        get() = when {
            rsi14 < 35.0 -> TechnicalSignal.OVERSOLD
            rsi14 > 70.0 -> TechnicalSignal.OVERBOUGHT
            isAboveSma50 && isAboveSma200 -> TechnicalSignal.BULLISH
            !isAboveSma50 && !isAboveSma200 -> TechnicalSignal.BEARISH
            else -> TechnicalSignal.NEUTRAL
        }
}

enum class TechnicalSignal(val label: String) {
    BULLISH("Bullish"),
    OVERSOLD("Oversold"),
    OVERBOUGHT("Overbought"),
    BEARISH("Bearish"),
    NEUTRAL("Neutral")
}

data class IndexSummary(
    val name: String,
    val points: Double,
    val change: Double,
    val changePercent: Double
)

data class SectorSummary(
    val sector: String,
    val stockCount: Int,
    val avgChangePercent: Double,
    val topLeader: String
)

data class PriceAlert(
    val symbol: String,
    val targetPrice: Double,
    val triggerAbove: Boolean
)

enum class ScreenerFilter(val label: String) {
    ALL("All"),
    KMI30("Shariah (KMI-30)"),
    LOW_PE("Low P/E (< 8)"),
    HIGH_YIELD("Yield (> 8%)"),
    OVERSOLD_RSI("RSI < 35"),
    ABOVE_SMA50("Above SMA 50"),
    NEAR_52W_LOW("Near 52W Low")
}

enum class SortOption(val label: String) {
    CHANGE_DESC("% Change"),
    PE_ASC("Lowest P/E"),
    YIELD_DESC("Highest Yield"),
    RSI_ASC("Lowest RSI"),
    VOLUME_DESC("Top Volume")
}
