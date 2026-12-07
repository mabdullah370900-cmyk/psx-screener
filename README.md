# PSX Pulse Screener (Android Prototype)

Clean, privacy-first **Pakistan Stock Exchange (PSX) Smart Screener & Technical/Fundamental Analyzer** built with **Kotlin + Jetpack Compose** using an offline sample PSX dataset.

## Features
- **Market Overview & Sector Heatmap:** Sample KSE-100 / KMI-30 / KSE-30 cards, Top Gainers / Losers / Volume tabs, and interactive sector heatmap tiles.
- **Smart Screener:** Search by symbol/company/sector, preset filters (`Shariah KMI-30`, `Low P/E (< 8)`, `Yield (> 8%)`, `RSI < 35`, `Above SMA 50`, `Near 52W Low`), sector filters, and sorting.
- **Technical & Fundamental Analyzer:** Interactive 30-day Compose Canvas chart with SMA-50 reference line, 52-week range indicator, RSI(14) zone bar, P/E, P/B, EPS, Dividend Yield, ROE, and a quick PKR investment & dividend estimator.
- **Watchlist & Price Alerts:** Local `SharedPreferences` persistence for favorite tickers and target price alerts.
- **Zero Invasive Permissions:** No camera, mic, location, storage, or tracking SDKs.

## Build APK via GitHub Actions
1. Push this `psx-screener` folder as a GitHub repository.
2. Open the **Actions** tab on GitHub and run **Build Android Debug APK** (`.github/workflows/build-apk.yml`).
3. Download the generated `psx-screener-debug-apk` artifact.
