package com.example.data

import com.example.ui.components.OhlcvCandle
import com.example.ui.components.OrderBookLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class LiveMarketEngine(scope: CoroutineScope) {

    private val _assets = MutableStateFlow(buildInitialAssets())
    val assets: StateFlow<List<MarketAsset>> = _assets.asStateFlow()

    private val _tickCount = MutableStateFlow(0L)
    val tickCount: StateFlow<Long> = _tickCount.asStateFlow()

    val stockNews: List<StockNewsItem> = listOf(
        StockNewsItem("n1", "NVDA", "Next-Gen Blackwell Enterprise Rack Shipments Exceed Wall Street Guidance", "Bloomberg Markets", "18m ago", true),
        StockNewsItem("n2", "AAPL", "Apple Services Margin Hits Record 74.2% as On-Device Silicon Upgrades Accelerate", "Reuters Finance", "1h ago", true),
        StockNewsItem("n3", "TSLA", "Autonomous Fleet Approvals Advance Across Two Major European Metro Corridors", "Financial Times", "2h ago", true),
        StockNewsItem("n4", "MSFT", "Cloud AI Infrastructure Capex Surges 19% YoY on Sovereign Compute Demand", "WSJ Markets", "4h ago", true),
        StockNewsItem("n5", "AMZN", "Global Logistics Automation Cuts Per-Unit Fulfillment Costs for Fourth Straight Quarter", "CNBC Pro", "6h ago", false)
    )

    val p2pOffers: MutableStateFlow<List<P2PMerchantOffer>> = MutableStateFlow(
        listOf(
            P2PMerchantOffer("o1", "Aurelia Desk OTC", true, 99.8, 4120, "USDT", "USD", 1.001, 100.0, 50000.0, 48200.0, listOf("Bank Transfer", "Zelle", "Wise"), true),
            P2PMerchantOffer("o2", "Sovereign Liquidity", true, 99.4, 2840, "USDT", "USD", 1.003, 50.0, 25000.0, 19500.0, listOf("Bank Transfer", "SEPA", "Local Pay"), true),
            P2PMerchantOffer("o3", "Kestrel Prime FX", true, 98.9, 1690, "USDT", "USD", 1.005, 20.0, 10000.0, 12400.0, listOf("Wise", "Revolut", "Local Pay"), true),
            P2PMerchantOffer("o4", "GoldBridge Capital", true, 99.6, 3310, "BTC", "USD", 94380.0, 500.0, 100000.0, 2.45, listOf("Bank Transfer", "Wise"), true),
            P2PMerchantOffer("o5", "Helios Exchange Desk", true, 99.2, 1950, "ETH", "USD", 3472.0, 200.0, 30000.0, 18.2, listOf("Bank Transfer", "Zelle"), true),
            P2PMerchantOffer("o6", "Meridian FastPay", true, 99.7, 5110, "USDT", "USD", 0.999, 50.0, 40000.0, 62000.0, listOf("Bank Transfer", "Wise", "Local Pay"), false),
            P2PMerchantOffer("o7", "Vanguard Cashout", true, 99.1, 1420, "USDT", "USD", 0.997, 25.0, 15000.0, 28400.0, listOf("Zelle", "SEPA"), false),
            P2PMerchantOffer("o8", "Bullion Direct", true, 99.5, 2290, "BTC", "USD", 94050.0, 250.0, 80000.0, 1.80, listOf("Bank Transfer"), false)
        )
    )

    val earnProducts: List<EarnProduct> = listOf(
        EarnProduct("earn_usdt_flex", "USDT", "USDT Flexible Vault", "FLEXIBLE", 8.40, 0, 10.0, "Instant Redeem"),
        EarnProduct("earn_usdc_flex", "USDC", "USDC Treasury Yield", "FLEXIBLE", 7.20, 0, 10.0, "Protected"),
        EarnProduct("earn_btc_flex", "BTC", "BTC Flexible Savings", "FLEXIBLE", 2.85, 0, 0.001, "Auto-Compound"),
        EarnProduct("earn_eth_fixed", "ETH", "ETH 30D Locked Yield", "FIXED", 6.40, 30, 0.05, "30 Days"),
        EarnProduct("earn_usdt_fixed", "USDT", "USDT 90D Institutional Fixed", "FIXED", 11.80, 90, 100.0, "High APR"),
        EarnProduct("earn_sol_stake", "SOL", "SOL Native Validator Staking", "STAKING", 7.65, 30, 1.0, "Validator"),
        EarnProduct("earn_bnb_stake", "BNB", "BNB Vault Staking", "STAKING", 5.90, 60, 0.5, "Launchpool"),
        EarnProduct("earn_ada_stake", "ADA", "ADA Delegated Staking", "STAKING", 4.80, 15, 50.0, "Liquid")
    )

    init {
        scope.launch {
            while (isActive) {
                delay(1800L)
                tickPrices()
            }
        }
    }

    private fun tickPrices() {
        val rng = Random(System.currentTimeMillis())
        _assets.update { list ->
            list.map { asset ->
                if (asset.symbol == "USDT" || asset.symbol == "USDC") return@map asset
                val volatility = when (asset.category) {
                    AssetCategory.FOREX -> 0.00045
                    AssetCategory.STOCK -> 0.0018
                    AssetCategory.CRYPTO, AssetCategory.FUTURES_USDTM, AssetCategory.FUTURES_COINM -> 0.0026
                }
                val deltaPct = (rng.nextDouble() - 0.495) * 2.0 * volatility
                val newPrice = (asset.price * (1.0 + deltaPct)).coerceAtLeast(0.0001)
                val newChange = (asset.change24h + deltaPct * 100.0).coerceIn(-28.0, 42.0)
                val nextSpark = (asset.sparkline.drop(1) + newPrice)
                asset.copy(
                    price = newPrice,
                    change24h = newChange,
                    high24h = max(asset.high24h, newPrice),
                    low24h = min(asset.low24h, newPrice),
                    sparkline = nextSpark
                )
            }
        }
        _tickCount.update { it + 1 }
    }

    fun generateOrderBook(price: Double, seedOffset: Long): Pair<List<OrderBookLevel>, List<OrderBookLevel>> {
        val rng = Random(price.toBits() xor seedOffset)
        val step = when {
            price >= 10000 -> 2.5
            price >= 1000 -> 0.45
            price >= 10 -> 0.02
            else -> 0.0004
        }
        val asks = (1..8).map { i ->
            val qty = (0.15 + rng.nextDouble() * 4.2) * (1000.0 / price.coerceAtLeast(1.0)).coerceIn(0.2, 45.0)
            OrderBookLevel(price + i * step, qty, (0.18f + rng.nextFloat() * 0.8f))
        }
        val bids = (1..8).map { i ->
            val qty = (0.15 + rng.nextDouble() * 4.2) * (1000.0 / price.coerceAtLeast(1.0)).coerceIn(0.2, 45.0)
            OrderBookLevel(price - i * step, qty, (0.18f + rng.nextFloat() * 0.8f))
        }
        return asks to bids
    }

    fun generateRecentTrades(price: Double, seedOffset: Long): List<RecentMarketTrade> {
        val rng = Random(price.toBits() xor (seedOffset * 31L))
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.US)
        val now = System.currentTimeMillis()
        return (0 until 12).map { i ->
            val isBuy = rng.nextBoolean()
            val jitter = (rng.nextDouble() - 0.5) * price * 0.0012
            val qty = (0.05 + rng.nextDouble() * 2.5) * (1000.0 / price.coerceAtLeast(1.0)).coerceIn(0.05, 50.0)
            RecentMarketTrade(
                id = "t_${seedOffset}_$i",
                price = (price + jitter).coerceAtLeast(0.0001),
                quantity = qty,
                isBuy = isBuy,
                timeLabel = fmt.format(Date(now - i * 4200L))
            )
        }
    }

    fun generateCandles(symbol: String, currentPrice: Double, timeframe: String, count: Int = 46): List<OhlcvCandle> {
        val tfMult = when (timeframe) {
            "1m" -> 0.0014
            "5m" -> 0.0028
            "15m" -> 0.0045
            "30m" -> 0.0065
            "1H" -> 0.010
            "4H" -> 0.018
            "1D" -> 0.032
            "1W" -> 0.055
            else -> 0.008
        }
        val seed = (symbol.hashCode() * 31L) xor (timeframe.hashCode() * 17L)
        val rng = Random(seed)
        val now = System.currentTimeMillis()

        // Generate backwards from currentPrice so last close matches live price cleanly
        val closes = DoubleArray(count)
        closes[count - 1] = currentPrice
        for (i in count - 2 downTo 0) {
            val wave = sin(i * 0.35) * tfMult * 0.35
            val noise = (rng.nextDouble() - 0.5) * tfMult * 1.4
            closes[i] = (closes[i + 1] / (1.0 + wave + noise)).coerceAtLeast(0.0001)
        }

        return List(count) { i ->
            val open = if (i == 0) closes[0] * (1.0 - tfMult * 0.25) else closes[i - 1]
            val close = closes[i]
            val wickUp = abs(rng.nextDouble()) * tfMult * 0.7 * max(open, close)
            val wickDown = abs(rng.nextDouble()) * tfMult * 0.7 * min(open, close)
            val high = max(open, close) + wickUp
            val low = (min(open, close) - wickDown).coerceAtLeast(0.0001)
            val volume = (400.0 + rng.nextDouble() * 3200.0) * (1.0 + abs(close - open) / max(open, 0.0001) * 45.0)
            OhlcvCandle(
                timestamp = now - (count - i) * 60_000L,
                open = open,
                high = high,
                low = low,
                close = close,
                volume = volume
            )
        }
    }

    fun addCustomP2POffer(offer: P2PMerchantOffer) {
        p2pOffers.update { listOf(offer) + it }
    }

    private fun makeSpark(base: Double, changePct: Double): List<Double> {
        val start = base / (1.0 + changePct / 100.0)
        return List(18) { i ->
            val frac = i / 17.0
            val curve = start + (base - start) * frac + sin(i * 0.9) * base * 0.008
            curve.coerceAtLeast(0.0001)
        }
    }

    private fun buildInitialAssets(): List<MarketAsset> = listOf(
        // Cryptocurrencies
        MarketAsset("BTC", "BTC/USDT", "Bitcoin", AssetCategory.CRYPTO, 94285.40, 3.84, 95640.0, 90420.0, 38_420_000_000.0, "$1.86T", "19.8M BTC", 99655.0, isTrending = true, sparkline = makeSpark(94285.40, 3.84), description = "Decentralized peer-to-peer digital store of value and settlement layer secured by Proof-of-Work."),
        MarketAsset("ETH", "ETH/USDT", "Ethereum", AssetCategory.CRYPTO, 3468.20, 2.46, 3542.0, 3365.0, 19_850_000_000.0, "$417.6B", "120.4M ETH", 4891.70, isTrending = true, sparkline = makeSpark(3468.20, 2.46), description = "Programmable global smart contract settlement network powering institutional DeFi and rollups."),
        MarketAsset("SOL", "SOL/USDT", "Solana", AssetCategory.CRYPTO, 218.65, 6.92, 224.80, 203.10, 6_410_000_000.0, "$103.8B", "474.9M SOL", 263.83, isTrending = true, sparkline = makeSpark(218.65, 6.92), description = "High-throughput Layer-1 blockchain engineered for sub-second trading and consumer applications."),
        MarketAsset("BNB", "BNB/USDT", "BNB", AssetCategory.CRYPTO, 682.40, 1.88, 694.20, 668.10, 2_190_000_000.0, "$98.3B", "144.0M BNB", 793.35, isTrending = true, sparkline = makeSpark(682.40, 1.88), description = "Utility and gas asset across the BNB Smart Chain ecosystem with quarterly supply burns."),
        MarketAsset("XRP", "XRP/USDT", "XRP", AssetCategory.CRYPTO, 2.3420, 8.15, 2.4180, 2.1250, 7_820_000_000.0, "$134.1B", "57.2B XRP", 3.84, isTrending = true, sparkline = makeSpark(2.3420, 8.15), description = "Cross-border institutional liquidity and settlement protocol built on the XRP Ledger."),
        MarketAsset("DOGE", "DOGE/USDT", "Dogecoin", AssetCategory.CRYPTO, 0.3685, -2.41, 0.3840, 0.3590, 3_420_000_000.0, "$54.2B", "147.1B DOGE", 0.7376, sparkline = makeSpark(0.3685, -2.41), description = "Community-driven digital currency with fast block times and broad retail liquidity."),
        MarketAsset("ADA", "ADA/USDT", "Cardano", AssetCategory.CRYPTO, 0.9840, -1.65, 1.0240, 0.9610, 1_540_000_000.0, "$34.6B", "35.1B ADA", 3.10, sparkline = makeSpark(0.9840, -1.65), description = "Peer-reviewed Proof-of-Stake blockchain built for verifiable governance and scalability."),
        MarketAsset("AVAX", "AVAX/USDT", "Avalanche", AssetCategory.CRYPTO, 44.82, 4.32, 46.10, 42.55, 980_000_000.0, "$18.4B", "409.8M AVAX", 146.22, isNewListing = true, sparkline = makeSpark(44.82, 4.32), description = "Sub-second finality smart contract platform supporting institutional subnets and RWA tokenization."),
        MarketAsset("LINK", "LINK/USDT", "Chainlink", AssetCategory.CRYPTO, 24.95, 5.18, 25.80, 23.40, 1_120_000_000.0, "$15.7B", "626.8M LINK", 52.88, isNewListing = true, sparkline = makeSpark(24.95, 5.18), description = "Industry-standard decentralized oracle network and Cross-Chain Interoperability Protocol."),
        MarketAsset("DOT", "DOT/USDT", "Polkadot", AssetCategory.CRYPTO, 8.64, -3.12, 9.05, 8.48, 490_000_000.0, "$13.1B", "1.52B DOT", 55.00, isNewListing = true, sparkline = makeSpark(8.64, -3.12), description = "Heterogeneous multichain protocol uniting specialized parachains under shared security."),
        MarketAsset("USDT", "USDT/USD", "Tether USD", AssetCategory.CRYPTO, 1.0000, 0.01, 1.0005, 0.9995, 84_500_000_000.0, "$139.2B", "139.2B USDT", 1.05, sparkline = List(18) { 1.0 }, description = "USD-pegged stablecoin serving as primary quote liquidity across global crypto venues."),
        MarketAsset("USDC", "USDC/USD", "USD Coin", AssetCategory.CRYPTO, 1.0000, 0.00, 1.0003, 0.9997, 9_400_000_000.0, "$42.8B", "42.8B USDC", 1.04, sparkline = List(18) { 1.0 }, description = "Regulated fully-reserved digital dollar redeemable 1:1 for US Dollars."),

        // Perpetual Futures (USDT-M & Coin-M)
        MarketAsset("BTCUSDT", "BTCUSDT Perp", "Bitcoin USDT-M Perpetual", AssetCategory.FUTURES_USDTM, 94312.80, 3.92, 95720.0, 90380.0, 62_400_000_000.0, fundingRate = 0.0102, sparkline = makeSpark(94312.80, 3.92)),
        MarketAsset("ETHUSDT", "ETHUSDT Perp", "Ethereum USDT-M Perpetual", AssetCategory.FUTURES_USDTM, 3471.50, 2.52, 3550.0, 3360.0, 28_100_000_000.0, fundingRate = 0.0094, sparkline = makeSpark(3471.50, 2.52)),
        MarketAsset("SOLUSDT", "SOLUSDT Perp", "Solana USDT-M Perpetual", AssetCategory.FUTURES_USDTM, 218.90, 7.05, 225.40, 202.90, 11_300_000_000.0, fundingRate = 0.0145, sparkline = makeSpark(218.90, 7.05)),
        MarketAsset("BTCUSD_CM", "BTCUSD CM Perp", "Bitcoin Coin-M Perpetual", AssetCategory.FUTURES_COINM, 94298.00, 3.85, 95680.0, 90400.0, 14_200_000_000.0, fundingRate = 0.0085, sparkline = makeSpark(94298.00, 3.85)),
        MarketAsset("ETHUSD_CM", "ETHUSD CM Perp", "Ethereum Coin-M Perpetual", AssetCategory.FUTURES_COINM, 3469.10, 2.41, 3544.0, 3362.0, 6_800_000_000.0, fundingRate = 0.0079, sparkline = makeSpark(3469.10, 2.41)),

        // Stocks
        MarketAsset("AAPL", "AAPL", "Apple Inc.", AssetCategory.STOCK, 234.60, 1.42, 236.20, 231.05, 48_200_000.0, "$3.56T", peRatio = "34.8x", dividendYield = "0.44%", sector = "Consumer Tech", isTrending = true, sparkline = makeSpark(234.60, 1.42), description = "Designs and manufactures consumer electronics, Apple Silicon, and global digital services."),
        MarketAsset("NVDA", "NVDA", "NVIDIA Corp.", AssetCategory.STOCK, 142.85, 4.18, 144.90, 136.70, 245_000_000.0, "$3.49T", peRatio = "51.2x", dividendYield = "0.03%", sector = "Semiconductors", isTrending = true, sparkline = makeSpark(142.85, 4.18), description = "Global leader in accelerated computing GPUs, data-center AI fabric, and autonomous platforms."),
        MarketAsset("TSLA", "TSLA", "Tesla Inc.", AssetCategory.STOCK, 348.20, -1.85, 357.40, 343.10, 89_500_000.0, "$1.11T", peRatio = "84.6x", dividendYield = "0.00%", sector = "EV & Robotics", sparkline = makeSpark(348.20, -1.85), description = "Electric vehicles, grid-scale battery storage, and real-world autonomous AI systems."),
        MarketAsset("MSFT", "MSFT", "Microsoft Corp.", AssetCategory.STOCK, 438.90, 0.94, 441.80, 434.20, 21_400_000.0, "$3.26T", peRatio = "35.9x", dividendYield = "0.75%", sector = "Enterprise Cloud", sparkline = makeSpark(438.90, 0.94), description = "Enterprise cloud infrastructure (Azure), productivity software, and AI copilot platforms."),
        MarketAsset("AMZN", "AMZN", "Amazon.com Inc.", AssetCategory.STOCK, 212.40, 2.15, 214.10, 207.80, 39_100_000.0, "$2.23T", peRatio = "44.2x", dividendYield = "0.00%", sector = "E-Commerce & Cloud", sparkline = makeSpark(212.40, 2.15), description = "Global retail fulfillment leader and AWS cloud computing provider."),
        MarketAsset("GOOGL", "GOOGL", "Alphabet Inc.", AssetCategory.STOCK, 184.75, 1.12, 186.20, 182.30, 26_300_000.0, "$2.28T", peRatio = "24.1x", dividendYield = "0.43%", sector = "AI & Digital Media", sparkline = makeSpark(184.75, 1.12), description = "Search, cloud AI, YouTube, Android, and frontier artificial intelligence research."),
        MarketAsset("META", "META", "Meta Platforms", AssetCategory.STOCK, 598.40, 1.76, 604.00, 588.10, 14_800_000.0, "$1.51T", peRatio = "27.8x", dividendYield = "0.33%", sector = "Social & Spatial", sparkline = makeSpark(598.40, 1.76), description = "Global social connectivity apps, digital advertising, and open-weights AI models."),

        // Forex Pairs (Major, Minor, Exotic)
        MarketAsset("EUR/USD", "EUR/USD", "Euro / US Dollar", AssetCategory.FOREX, 1.0846, 0.24, 1.0872, 1.0804, 1_450_000_000.0, spreadPips = 0.6, forexTier = ForexTier.MAJOR, sparkline = makeSpark(1.0846, 0.24)),
        MarketAsset("GBP/USD", "GBP/USD", "British Pound / US Dollar", AssetCategory.FOREX, 1.2734, 0.31, 1.2768, 1.2682, 980_000_000.0, spreadPips = 0.9, forexTier = ForexTier.MAJOR, sparkline = makeSpark(1.2734, 0.31)),
        MarketAsset("USD/JPY", "USD/JPY", "US Dollar / Japanese Yen", AssetCategory.FOREX, 152.48, -0.38, 153.20, 151.90, 1_210_000_000.0, spreadPips = 0.7, forexTier = ForexTier.MAJOR, sparkline = makeSpark(152.48, -0.38)),
        MarketAsset("USD/CHF", "USD/CHF", "US Dollar / Swiss Franc", AssetCategory.FOREX, 0.8812, -0.15, 0.8845, 0.8790, 540_000_000.0, spreadPips = 1.0, forexTier = ForexTier.MAJOR, sparkline = makeSpark(0.8812, -0.15)),
        MarketAsset("AUD/USD", "AUD/USD", "Australian Dollar / US Dollar", AssetCategory.FOREX, 0.6542, 0.42, 0.6570, 0.6508, 620_000_000.0, spreadPips = 0.8, forexTier = ForexTier.MAJOR, sparkline = makeSpark(0.6542, 0.42)),
        MarketAsset("USD/CAD", "USD/CAD", "US Dollar / Canadian Dollar", AssetCategory.FOREX, 1.3915, -0.21, 1.3958, 1.3885, 590_000_000.0, spreadPips = 1.1, forexTier = ForexTier.MAJOR, sparkline = makeSpark(1.3915, -0.21)),
        MarketAsset("NZD/USD", "NZD/USD", "New Zealand Dollar / USD", AssetCategory.FOREX, 0.5948, 0.19, 0.5974, 0.5920, 380_000_000.0, spreadPips = 1.2, forexTier = ForexTier.MAJOR, sparkline = makeSpark(0.5948, 0.19)),
        MarketAsset("EUR/GBP", "EUR/GBP", "Euro / British Pound", AssetCategory.FOREX, 0.8518, -0.11, 0.8542, 0.8495, 420_000_000.0, spreadPips = 1.3, forexTier = ForexTier.MINOR, sparkline = makeSpark(0.8518, -0.11)),
        MarketAsset("GBP/JPY", "GBP/JPY", "British Pound / Japanese Yen", AssetCategory.FOREX, 194.18, 0.46, 195.05, 193.20, 510_000_000.0, spreadPips = 1.8, forexTier = ForexTier.MINOR, sparkline = makeSpark(194.18, 0.46)),
        MarketAsset("USD/TRY", "USD/TRY", "US Dollar / Turkish Lira", AssetCategory.FOREX, 34.420, 0.14, 34.510, 34.280, 190_000_000.0, spreadPips = 4.2, forexTier = ForexTier.EXOTIC, sparkline = makeSpark(34.420, 0.14))
    )
}
