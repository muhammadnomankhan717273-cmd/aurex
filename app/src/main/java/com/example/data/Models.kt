package com.example.data

enum class AssetCategory(val label: String) {
    CRYPTO("Crypto"),
    FUTURES_USDTM("USDT-M"),
    FUTURES_COINM("Coin-M"),
    STOCK("Stocks"),
    FOREX("Forex")
}

enum class ForexTier(val label: String) {
    MAJOR("Major"),
    MINOR("Minor"),
    EXOTIC("Exotic")
}

data class MarketAsset(
    val symbol: String,
    val pair: String,
    val name: String,
    val category: AssetCategory,
    val price: Double,
    val change24h: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: String = "",
    val circulatingSupply: String = "",
    val ath: Double = 0.0,
    val fundingRate: Double = 0.01,
    val spreadPips: Double = 0.8,
    val forexTier: ForexTier = ForexTier.MAJOR,
    val isTrending: Boolean = false,
    val isNewListing: Boolean = false,
    val sparkline: List<Double> = emptyList(),
    val description: String = "",
    val peRatio: String = "",
    val dividendYield: String = "",
    val sector: String = ""
)

data class RecentMarketTrade(
    val id: String,
    val price: Double,
    val quantity: Double,
    val isBuy: Boolean,
    val timeLabel: String
)

data class StockNewsItem(
    val id: String,
    val ticker: String,
    val headline: String,
    val source: String,
    val timeAgo: String,
    val isBullish: Boolean
)

data class P2PMerchantOffer(
    val id: String,
    val merchantName: String,
    val isVerified: Boolean,
    val completionRate: Double,
    val completedOrders: Int,
    val asset: String,
    val fiat: String,
    val price: Double,
    val minLimit: Double,
    val maxLimit: Double,
    val availableCrypto: Double,
    val paymentMethods: List<String>,
    val isUserBuying: Boolean
)

data class EarnProduct(
    val id: String,
    val asset: String,
    val name: String,
    val type: String, // FLEXIBLE, FIXED, STAKING
    val aprPercent: Double,
    val durationDays: Int, // 0 for flexible
    val minAmount: Double,
    val tag: String
)

data class SavedAddress(
    val id: String,
    val label: String,
    val asset: String,
    val network: String,
    val address: String
)

data class DeviceSession(
    val id: String,
    val deviceName: String,
    val location: String,
    val ipAddress: String,
    val lastActive: String,
    val isCurrent: Boolean
)

data class TradeOutcome(
    val isSuccess: Boolean,
    val title: String,
    val message: String
)
