package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AssetCategory
import com.example.data.DeviceSession
import com.example.data.EarnProduct
import com.example.data.LiveMarketEngine
import com.example.data.MarketAsset
import com.example.data.P2PMerchantOffer
import com.example.data.PreferencesRepository
import com.example.data.SavedAddress
import com.example.data.TradeOutcome
import com.example.data.UserPreferences
import com.example.data.local.AurexDatabase
import com.example.data.local.EarnSubscriptionEntity
import com.example.data.local.FavoriteAssetEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OpenPositionEntity
import com.example.data.local.P2PChatMessageEntity
import com.example.data.local.P2POrderEntity
import com.example.data.local.TradeOrderEntity
import com.example.data.local.WalletBalanceEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.local.seedInitialPortfolioIfNeeded
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

class AurexViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AurexDatabase.getInstance(application)
    private val dao = db.aurexDao()
    private val prefsRepo = PreferencesRepository(application)
    val marketEngine = LiveMarketEngine(viewModelScope)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserPreferences()
    )

    val assets: StateFlow<List<MarketAsset>> = marketEngine.assets
    val tickCount: StateFlow<Long> = marketEngine.tickCount
    val p2pOffers: StateFlow<List<P2PMerchantOffer>> = marketEngine.p2pOffers
    val earnProducts: List<EarnProduct> = marketEngine.earnProducts
    val stockNews = marketEngine.stockNews

    val balances: StateFlow<List<WalletBalanceEntity>> = dao.observeBalances().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val orders: StateFlow<List<TradeOrderEntity>> = dao.observeOrders().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val positions: StateFlow<List<OpenPositionEntity>> = dao.observePositions().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val transactions: StateFlow<List<WalletTransactionEntity>> = dao.observeTransactions().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val p2pOrders: StateFlow<List<P2POrderEntity>> = dao.observeP2POrders().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val earnSubscriptions: StateFlow<List<EarnSubscriptionEntity>> = dao.observeEarnSubscriptions().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val notifications: StateFlow<List<NotificationEntity>> = dao.observeNotifications().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val favorites: StateFlow<Set<String>> = dao.observeFavorites()
        .map { list -> list.map { it.symbol }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val unreadNotificationsCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _tradeOutcome = MutableStateFlow<TradeOutcome?>(null)
    val tradeOutcome: StateFlow<TradeOutcome?> = _tradeOutcome.asStateFlow()

    private val _selectedTradeMode = MutableStateFlow("SPOT") // SPOT, FUTURES, STOCKS, FOREX, BINARY
    val selectedTradeMode: StateFlow<String> = _selectedTradeMode.asStateFlow()

    private val _selectedSymbol = MutableStateFlow("BTC")
    val selectedSymbol: StateFlow<String> = _selectedSymbol.asStateFlow()

    private val _savedAddresses = MutableStateFlow(
        listOf(
            SavedAddress("a1", "Ledger Vault BTC", "BTC", "BTC", "bc1q9x8k2m4p7n6v0r5t3w8z4q1y9c2k7m2p"),
            SavedAddress("a2", "Cold Storage ERC20", "USDT", "ERC20", "0x71C7656EC7ab88b098defB751B7401B5f6d8976F"),
            SavedAddress("a3", "Treasury TRC20", "USDT", "TRC20", "TX8p9K4rQ2vM7zL6nB3wS5jC1fH9dE2uA4"),
            SavedAddress("a4", "Solana Phantom", "SOL", "SOL", "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU")
        )
    )
    val savedAddresses: StateFlow<List<SavedAddress>> = _savedAddresses.asStateFlow()

    private val _deviceSessions = MutableStateFlow(
        listOf(
            DeviceSession("d1", "Pixel 9 Pro · Android 16", "New York, US", "192.168.14.82", "Active now", true),
            DeviceSession("d2", "Aurex Web Terminal · Chrome", "London, UK", "84.192.41.10", "2 hours ago", false),
            DeviceSession("d3", "MacBook Pro · Aurex Desktop", "Zurich, CH", "178.197.22.5", "Yesterday", false)
        )
    )
    val deviceSessions: StateFlow<List<DeviceSession>> = _deviceSessions.asStateFlow()

    private val _supportChatMessages = MutableStateFlow(
        listOf(
            Triple("Aurex Concierge", "Welcome to Aurex Priority Support. How can we assist your trading desk today?", false)
        )
    )
    val supportChatMessages: StateFlow<List<Triple<String, String, Boolean>>> = _supportChatMessages.asStateFlow()

    private val _clockNow = MutableStateFlow(System.currentTimeMillis())
    val clockNow: StateFlow<Long> = _clockNow.asStateFlow()

    init {
        viewModelScope.launch {
            seedInitialPortfolioIfNeeded(dao)
        }
        // Binary Options 1-second settlement ticker
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val now = System.currentTimeMillis()
                _clockNow.value = now
                settleExpiredBinaryTrades(now)
            }
        }
    }

    fun dismissOutcome() {
        _tradeOutcome.value = null
    }

    fun openTradeFor(mode: String, symbol: String) {
        _selectedTradeMode.value = mode
        _selectedSymbol.value = symbol
    }

    fun setTradeMode(mode: String) {
        _selectedTradeMode.value = mode
    }

    fun setSelectedSymbol(symbol: String) {
        _selectedSymbol.value = symbol
    }

    fun getAssetBySymbol(symbol: String): MarketAsset {
        val list = assets.value
        return list.firstOrNull { it.symbol.equals(symbol, true) || it.pair.equals(symbol, true) }
            ?: list.first()
    }

    fun priceForAsset(asset: String): Double {
        if (asset == "USDT" || asset == "USDC" || asset == "USD") return 1.0
        return assets.value.firstOrNull { it.symbol == asset }?.price ?: 1.0
    }

    fun computeTotalPortfolioUsd(): Double {
        val walletSum = balances.value.sumOf { (it.available + it.locked) * priceForAsset(it.asset) }
        val unrealizedPnl = positions.value.filter { it.marketCategory != "BINARY" }.sumOf { computeUnrealizedPnl(it) }
        return (walletSum + unrealizedPnl).coerceAtLeast(0.0)
    }

    fun computeUnrealizedPnl(pos: OpenPositionEntity): Double {
        val currentPrice = getAssetBySymbol(pos.symbol).price
        val diff = when (pos.side) {
            "SHORT", "SELL" -> pos.entryPrice - currentPrice
            else -> currentPrice - pos.entryPrice
        }
        return when (pos.marketCategory) {
            "FOREX" -> diff * pos.quantity * 10000.0
            else -> diff * pos.quantity
        }
    }

    // ---- SPOT EXECUTION ----
    fun executeSpotOrder(
        symbol: String,
        isBuy: Boolean,
        orderType: String,
        price: Double,
        quantity: Double
    ) {
        viewModelScope.launch {
            if (quantity <= 0.0 || price <= 0.0) {
                _tradeOutcome.value = TradeOutcome(false, "Invalid Order", "Please enter a valid price and quantity.")
                return@launch
            }
            val totalUsdt = price * quantity
            val usdtBal = dao.getBalanceById("SPOT_USDT") ?: WalletBalanceEntity("SPOT_USDT", "SPOT", "USDT", 0.0)
            val coinBal = dao.getBalanceById("SPOT_$symbol") ?: WalletBalanceEntity("SPOT_$symbol", "SPOT", symbol, 0.0)

            if (isBuy) {
                if (usdtBal.available < totalUsdt) {
                    _tradeOutcome.value = TradeOutcome(false, "Insufficient USDT Balance", "You need $${String.format(Locale.US, "%,.2f", totalUsdt)} USDT available in your Spot Wallet.")
                    return@launch
                }
                if (orderType == "MARKET") {
                    dao.upsertBalance(usdtBal.copy(available = usdtBal.available - totalUsdt))
                    dao.upsertBalance(coinBal.copy(available = coinBal.available + quantity))
                } else {
                    dao.upsertBalance(usdtBal.copy(available = usdtBal.available - totalUsdt, locked = usdtBal.locked + totalUsdt))
                }
            } else {
                if (coinBal.available < quantity) {
                    _tradeOutcome.value = TradeOutcome(false, "Insufficient $symbol Balance", "Available $symbol balance is ${String.format(Locale.US, "%.4f", coinBal.available)}.")
                    return@launch
                }
                if (orderType == "MARKET") {
                    dao.upsertBalance(coinBal.copy(available = coinBal.available - quantity))
                    dao.upsertBalance(usdtBal.copy(available = usdtBal.available + totalUsdt))
                } else {
                    dao.upsertBalance(coinBal.copy(available = coinBal.available - quantity, locked = coinBal.locked + quantity))
                }
            }

            val status = if (orderType == "MARKET") "FILLED" else "OPEN"
            dao.insertOrder(
                TradeOrderEntity(
                    marketCategory = "SPOT",
                    symbol = "$symbol/USDT",
                    side = if (isBuy) "BUY" else "SELL",
                    orderType = orderType,
                    price = price,
                    quantity = quantity,
                    totalValue = totalUsdt,
                    status = status
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    category = "ORDER",
                    title = "Spot ${if (isBuy) "Buy" else "Sell"} $status · $symbol/USDT",
                    body = "${String.format(Locale.US, "%.4f", quantity)} $symbol @ $${String.format(Locale.US, "%,.2f", price)}"
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                if (status == "FILLED") "Spot Order Executed" else "Limit Order Placed",
                "${if (isBuy) "Bought" else "Sold"} ${String.format(Locale.US, "%.4f", quantity)} $symbol at $${String.format(Locale.US, "%,.2f", price)}."
            )
        }
    }

    fun cancelSpotOrder(order: TradeOrderEntity) {
        viewModelScope.launch {
            dao.updateOrderStatus(order.id, "CANCELLED")
            val baseSymbol = order.symbol.substringBefore("/")
            if (order.side == "BUY") {
                val usdt = dao.getBalanceById("SPOT_USDT")
                if (usdt != null) {
                    val unlock = order.totalValue.coerceAtMost(usdt.locked)
                    dao.upsertBalance(usdt.copy(available = usdt.available + unlock, locked = usdt.locked - unlock))
                }
            } else {
                val coin = dao.getBalanceById("SPOT_$baseSymbol")
                if (coin != null) {
                    val unlock = order.quantity.coerceAtMost(coin.locked)
                    dao.upsertBalance(coin.copy(available = coin.available + unlock, locked = coin.locked - unlock))
                }
            }
        }
    }

    // ---- FUTURES EXECUTION ----
    fun openFuturesPosition(
        symbol: String,
        isLong: Boolean,
        marginMode: String,
        leverage: Int,
        orderType: String,
        price: Double,
        marginUsdt: Double,
        takeProfit: Double?,
        stopLoss: Double?
    ) {
        viewModelScope.launch {
            if (marginUsdt <= 0.0 || price <= 0.0) {
                _tradeOutcome.value = TradeOutcome(false, "Invalid Margin", "Enter a valid margin amount.")
                return@launch
            }
            val futBal = dao.getBalanceById("FUTURES_USDT") ?: WalletBalanceEntity("FUTURES_USDT", "FUTURES", "USDT", 0.0)
            if (futBal.available < marginUsdt) {
                _tradeOutcome.value = TradeOutcome(false, "Insufficient Futures Margin", "Transfer USDT to your Futures Wallet to open this position.")
                return@launch
            }
            val notional = marginUsdt * leverage
            val qty = notional / price
            dao.upsertBalance(futBal.copy(available = futBal.available - marginUsdt, locked = futBal.locked + marginUsdt))
            dao.insertPosition(
                OpenPositionEntity(
                    marketCategory = "FUTURES",
                    symbol = symbol,
                    side = if (isLong) "LONG" else "SHORT",
                    marginMode = marginMode,
                    leverage = leverage,
                    entryPrice = price,
                    quantity = qty,
                    marginUsed = marginUsdt,
                    takeProfit = takeProfit,
                    stopLoss = stopLoss
                )
            )
            dao.insertOrder(
                TradeOrderEntity(
                    marketCategory = "FUTURES",
                    symbol = symbol,
                    side = if (isLong) "LONG" else "SHORT",
                    orderType = orderType,
                    price = price,
                    quantity = qty,
                    totalValue = notional,
                    status = "FILLED"
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    category = "ORDER",
                    title = "Futures ${if (isLong) "Long" else "Short"} ${leverage}x · $symbol",
                    body = "Position opened at $${String.format(Locale.US, "%,.2f", price)} ($marginMode Margin)."
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                "Perpetual Position Opened",
                "${if (isLong) "Long" else "Short"} ${leverage}x $symbol ($marginMode) with $${String.format(Locale.US, "%,.2f", marginUsdt)} margin."
            )
        }
    }

    fun closePosition(position: OpenPositionEntity, fraction: Double = 1.0) {
        viewModelScope.launch {
            val pct = fraction.coerceIn(0.1, 1.0)
            val realizedPnl = computeUnrealizedPnl(position) * pct
            val returnedMargin = position.marginUsed * pct
            val currentPrice = getAssetBySymbol(position.symbol).price

            val walletId = if (position.marketCategory == "FUTURES") "FUTURES_USDT" else "SPOT_USDT"
            val walletAccount = if (position.marketCategory == "FUTURES") "FUTURES" else "SPOT"
            val bal = dao.getBalanceById(walletId) ?: WalletBalanceEntity(walletId, walletAccount, "USDT", 0.0)
            val nextLocked = (bal.locked - returnedMargin).coerceAtLeast(0.0)
            val credit = (returnedMargin + realizedPnl).coerceAtLeast(0.0)
            dao.upsertBalance(bal.copy(available = bal.available + credit, locked = nextLocked))

            if (pct >= 0.99) {
                dao.deletePosition(position.id)
            } else {
                dao.updatePosition(
                    position.copy(
                        quantity = position.quantity * (1.0 - pct),
                        marginUsed = position.marginUsed * (1.0 - pct)
                    )
                )
            }
            dao.insertOrder(
                TradeOrderEntity(
                    marketCategory = position.marketCategory,
                    symbol = position.symbol,
                    side = "CLOSE_${position.side}",
                    orderType = "MARKET",
                    price = currentPrice,
                    quantity = position.quantity * pct,
                    totalValue = currentPrice * position.quantity * pct,
                    status = "FILLED",
                    pnl = realizedPnl
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                if (pct >= 0.99) "Position Closed" else "Partial Close Executed",
                "Realized PnL: ${if (realizedPnl >= 0) "+" else ""}$${String.format(Locale.US, "%,.2f", realizedPnl)}"
            )
        }
    }

    // ---- STOCK EXECUTION ----
    fun executeStockOrder(symbol: String, isBuy: Boolean, orderType: String, price: Double, shares: Double) {
        viewModelScope.launch {
            if (shares <= 0.0 || price <= 0.0) {
                _tradeOutcome.value = TradeOutcome(false, "Invalid Quantity", "Enter a valid number of shares.")
                return@launch
            }
            val total = price * shares
            val usdt = dao.getBalanceById("SPOT_USDT") ?: WalletBalanceEntity("SPOT_USDT", "SPOT", "USDT", 0.0)
            if (isBuy) {
                if (usdt.available < total) {
                    _tradeOutcome.value = TradeOutcome(false, "Insufficient Buying Power", "Need $${String.format(Locale.US, "%,.2f", total)} available.")
                    return@launch
                }
                dao.upsertBalance(usdt.copy(available = usdt.available - total))
                dao.insertPosition(
                    OpenPositionEntity(
                        marketCategory = "STOCK",
                        symbol = symbol,
                        side = "BUY",
                        marginMode = "Cash",
                        leverage = 1,
                        entryPrice = price,
                        quantity = shares,
                        marginUsed = total
                    )
                )
            } else {
                dao.upsertBalance(usdt.copy(available = usdt.available + total))
            }
            dao.insertOrder(
                TradeOrderEntity(
                    marketCategory = "STOCK",
                    symbol = symbol,
                    side = if (isBuy) "BUY" else "SELL",
                    orderType = orderType,
                    price = price,
                    quantity = shares,
                    totalValue = total,
                    status = "FILLED"
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                "Stock Order Executed",
                "${if (isBuy) "Purchased" else "Sold"} ${String.format(Locale.US, "%.2f", shares)} shares of $symbol @ $${String.format(Locale.US, "%.2f", price)}."
            )
        }
    }

    // ---- FOREX EXECUTION ----
    fun openForexPosition(
        pair: String,
        isBuy: Boolean,
        lotSize: Double,
        entryPrice: Double,
        stopLoss: Double?,
        takeProfit: Double?
    ) {
        viewModelScope.launch {
            val marginNeeded = (lotSize * 2000.0).coerceAtLeast(10.0)
            val usdt = dao.getBalanceById("SPOT_USDT") ?: WalletBalanceEntity("SPOT_USDT", "SPOT", "USDT", 0.0)
            if (usdt.available < marginNeeded) {
                _tradeOutcome.value = TradeOutcome(false, "Insufficient FX Margin", "Required margin: $${String.format(Locale.US, "%,.2f", marginNeeded)}.")
                return@launch
            }
            dao.upsertBalance(usdt.copy(available = usdt.available - marginNeeded, locked = usdt.locked + marginNeeded))
            dao.insertPosition(
                OpenPositionEntity(
                    marketCategory = "FOREX",
                    symbol = pair,
                    side = if (isBuy) "BUY" else "SELL",
                    marginMode = "Cross",
                    leverage = 50,
                    entryPrice = entryPrice,
                    quantity = lotSize,
                    marginUsed = marginNeeded,
                    takeProfit = takeProfit,
                    stopLoss = stopLoss
                )
            )
            dao.insertOrder(
                TradeOrderEntity(
                    marketCategory = "FOREX",
                    symbol = pair,
                    side = if (isBuy) "BUY" else "SELL",
                    orderType = "MARKET",
                    price = entryPrice,
                    quantity = lotSize,
                    totalValue = marginNeeded,
                    status = "FILLED"
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                "Forex Trade Opened",
                "${if (isBuy) "Buy" else "Sell"} ${String.format(Locale.US, "%.2f", lotSize)} lots of $pair @ ${String.format(Locale.US, "%.4f", entryPrice)}."
            )
        }
    }

    // ---- BINARY OPTIONS EXECUTION ----
    fun placeBinaryOption(symbol: String, isUp: Boolean, investment: Double, durationSeconds: Int, payoutPercent: Int) {
        viewModelScope.launch {
            if (!preferences.value.isDemoMode) {
                _tradeOutcome.value = TradeOutcome(
                    false,
                    "Real-Money Mode Locked",
                    "Switch back to Simulated Demo Mode to practice binary option contracts safely."
                )
                return@launch
            }
            val usdt = dao.getBalanceById("SPOT_USDT") ?: WalletBalanceEntity("SPOT_USDT", "SPOT", "USDT", 0.0)
            if (usdt.available < investment || investment <= 0.0) {
                _tradeOutcome.value = TradeOutcome(false, "Insufficient Demo Balance", "Enter a valid stake within available funds.")
                return@launch
            }
            val entry = getAssetBySymbol(symbol).price
            dao.upsertBalance(usdt.copy(available = usdt.available - investment))
            dao.insertPosition(
                OpenPositionEntity(
                    marketCategory = "BINARY",
                    symbol = symbol,
                    side = if (isUp) "UP" else "DOWN",
                    marginMode = "Demo",
                    leverage = 1,
                    entryPrice = entry,
                    quantity = investment,
                    marginUsed = investment,
                    payoutPercent = payoutPercent,
                    expiresAtMillis = System.currentTimeMillis() + durationSeconds * 1000L
                )
            )
        }
    }

    private suspend fun settleExpiredBinaryTrades(now: Long) {
        val expired = positions.value.filter { it.marketCategory == "BINARY" && it.expiresAtMillis in 1..now }
        for (pos in expired) {
            val current = getAssetBySymbol(pos.symbol).price
            val won = if (pos.side == "UP") current >= pos.entryPrice else current <= pos.entryPrice
            val profit = if (won) pos.marginUsed * (pos.payoutPercent / 100.0) else -pos.marginUsed
            if (won) {
                val usdt = dao.getBalanceById("SPOT_USDT") ?: WalletBalanceEntity("SPOT_USDT", "SPOT", "USDT", 0.0)
                dao.upsertBalance(usdt.copy(available = usdt.available + pos.marginUsed + profit))
            }
            dao.deletePosition(pos.id)
            dao.insertOrder(
                TradeOrderEntity(
                    marketCategory = "BINARY",
                    symbol = pos.symbol,
                    side = pos.side,
                    orderType = "BINARY",
                    price = current,
                    quantity = pos.marginUsed,
                    totalValue = pos.marginUsed,
                    status = if (won) "WON" else "LOST",
                    pnl = profit
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    category = "ORDER",
                    title = "Binary ${pos.symbol} ${if (won) "In The Money" else "Expired"}",
                    body = "${pos.side} contract settled at ${String.format(Locale.US, "%.4f", current)} · PnL ${if (profit >= 0) "+" else ""}$${String.format(Locale.US, "%.2f", profit)}"
                )
            )
        }
    }

    // ---- WALLET: DEPOSIT, WITHDRAW, INTERNAL TRANSFER ----
    fun simulateDeposit(asset: String, network: String, amount: Double, simulateFailure: Boolean = false) {
        viewModelScope.launch {
            if (amount <= 0.0) return@launch
            val txId = dao.insertTransaction(
                WalletTransactionEntity(
                    type = "DEPOSIT",
                    asset = asset,
                    network = network,
                    amount = amount,
                    fee = 0.0,
                    detail = "$network Network Deposit",
                    status = "PENDING",
                    txHash = "0x${abs((asset + System.currentTimeMillis()).hashCode()).toString(16)}a8f2"
                )
            )
            delay(1800L)
            if (simulateFailure) {
                dao.updateTransactionStatus(txId, "FAILED")
                dao.insertNotification(
                    NotificationEntity(
                        category = "DEPOSIT",
                        title = "Deposit Failed · $asset",
                        body = "Network confirmation failed on $network. Please verify network selection."
                    )
                )
                _tradeOutcome.value = TradeOutcome(false, "Deposit Failed", "Simulated network mismatch on $network. No funds credited.")
            } else {
                dao.updateTransactionStatus(txId, "SUCCESS")
                val bal = dao.getBalanceById("SPOT_$asset") ?: WalletBalanceEntity("SPOT_$asset", "SPOT", asset, 0.0)
                dao.upsertBalance(bal.copy(available = bal.available + amount))
                dao.insertNotification(
                    NotificationEntity(
                        category = "DEPOSIT",
                        title = "Deposit Credited · ${String.format(Locale.US, "%.4f", amount)} $asset",
                        body = "Confirmed on $network and added to your Spot Wallet."
                    )
                )
                _tradeOutcome.value = TradeOutcome(true, "Deposit Confirmed", "${String.format(Locale.US, "%.4f", amount)} $asset credited via $network.")
            }
        }
    }

    fun executeWithdrawal(asset: String, network: String, address: String, amount: Double, fee: Double) {
        viewModelScope.launch {
            if (address.length < 8 || amount <= fee) {
                _tradeOutcome.value = TradeOutcome(false, "Invalid Withdrawal", "Check destination address and ensure amount exceeds network fee.")
                return@launch
            }
            val bal = dao.getBalanceById("SPOT_$asset") ?: WalletBalanceEntity("SPOT_$asset", "SPOT", asset, 0.0)
            if (bal.available < amount) {
                _tradeOutcome.value = TradeOutcome(false, "Insufficient Balance", "Available $asset: ${String.format(Locale.US, "%.4f", bal.available)}.")
                return@launch
            }
            dao.upsertBalance(bal.copy(available = bal.available - amount))
            dao.insertTransaction(
                WalletTransactionEntity(
                    type = "WITHDRAWAL",
                    asset = asset,
                    network = network,
                    amount = amount - fee,
                    fee = fee,
                    detail = address.take(10) + "..." + address.takeLast(6),
                    status = "SUCCESS",
                    txHash = "0x${abs(address.hashCode()).toString(16)}d91c"
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    category = "WITHDRAWAL",
                    title = "Withdrawal Sent · ${String.format(Locale.US, "%.4f", amount - fee)} $asset",
                    body = "Broadcast on $network to ${address.take(8)}...${address.takeLast(4)}."
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                "Withdrawal Submitted",
                "Sent ${String.format(Locale.US, "%.4f", amount - fee)} $asset (Fee: $fee $asset) on $network."
            )
        }
    }

    fun executeInternalTransfer(asset: String, fromWallet: String, toWallet: String, amount: Double) {
        viewModelScope.launch {
            if (fromWallet == toWallet || amount <= 0.0) {
                _tradeOutcome.value = TradeOutcome(false, "Invalid Transfer", "Choose two different wallets and a positive amount.")
                return@launch
            }
            val fromBal = dao.getBalanceById("${fromWallet}_$asset")
                ?: WalletBalanceEntity("${fromWallet}_$asset", fromWallet, asset, 0.0)
            if (fromBal.available < amount) {
                _tradeOutcome.value = TradeOutcome(false, "Insufficient Balance", "Available in $fromWallet: ${String.format(Locale.US, "%.4f", fromBal.available)} $asset.")
                return@launch
            }
            val toBal = dao.getBalanceById("${toWallet}_$asset")
                ?: WalletBalanceEntity("${toWallet}_$asset", toWallet, asset, 0.0)
            dao.upsertBalance(fromBal.copy(available = fromBal.available - amount))
            dao.upsertBalance(toBal.copy(available = toBal.available + amount))
            dao.insertTransaction(
                WalletTransactionEntity(
                    type = "TRANSFER",
                    asset = asset,
                    network = "Internal",
                    amount = amount,
                    fee = 0.0,
                    detail = "$fromWallet → $toWallet",
                    status = "SUCCESS",
                    txHash = "INT-${System.currentTimeMillis() % 1000000}"
                )
            )
            _tradeOutcome.value = TradeOutcome(
                true,
                "Transfer Completed",
                "Moved ${String.format(Locale.US, "%.4f", amount)} $asset from $fromWallet to $toWallet with 0 fees."
            )
        }
    }

    // ---- P2P MARKETPLACE ----
    fun createP2POrder(offer: P2PMerchantOffer, fiatAmount: Double, paymentMethod: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val cryptoAmt = fiatAmount / offer.price
            val id = dao.insertP2POrder(
                P2POrderEntity(
                    merchantName = offer.merchantName,
                    asset = offer.asset,
                    fiat = offer.fiat,
                    isBuy = offer.isUserBuying,
                    fiatAmount = fiatAmount,
                    cryptoAmount = cryptoAmt,
                    unitPrice = offer.price,
                    paymentMethod = paymentMethod,
                    status = "AWAITING_PAYMENT"
                )
            )
            dao.insertP2PMessage(
                P2PChatMessageEntity(
                    orderId = id,
                    senderName = offer.merchantName,
                    content = "Order #$id created. Please complete transfer via $paymentMethod and tap 'Mark as Paid'.",
                    isMe = false
                )
            )
            onCreated(id)
        }
    }

    fun observeP2PChat(orderId: Long): Flow<List<P2PChatMessageEntity>> = dao.observeP2PChat(orderId)

    fun sendP2PMessage(orderId: Long, merchantName: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insertP2PMessage(P2PChatMessageEntity(orderId = orderId, senderName = "You", content = text.trim(), isMe = true))
            delay(850L)
            dao.insertP2PMessage(
                P2PChatMessageEntity(
                    orderId = orderId,
                    senderName = merchantName,
                    content = "Received your message. Standing by to verify payment and release escrow promptly.",
                    isMe = false
                )
            )
        }
    }

    fun updateP2POrderStatus(order: P2POrderEntity, newStatus: String) {
        viewModelScope.launch {
            dao.updateP2POrderStatus(order.id, newStatus)
            if (newStatus == "RELEASED") {
                val funding = dao.getBalanceById("FUNDING_${order.asset}")
                    ?: WalletBalanceEntity("FUNDING_${order.asset}", "FUNDING", order.asset, 0.0)
                val updatedAvail = if (order.isBuy) funding.available + order.cryptoAmount
                else (funding.available - order.cryptoAmount).coerceAtLeast(0.0)
                dao.upsertBalance(funding.copy(available = updatedAvail))
                dao.insertNotification(
                    NotificationEntity(
                        category = "ORDER",
                        title = "P2P Crypto Released · ${String.format(Locale.US, "%.4f", order.cryptoAmount)} ${order.asset}",
                        body = "Escrow order #${order.id} with ${order.merchantName} completed."
                    )
                )
            }
        }
    }

    fun publishP2PAd(asset: String, fiat: String, isBuy: Boolean, price: Double, minLimit: Double, maxLimit: Double, methods: List<String>) {
        marketEngine.addCustomP2POffer(
            P2PMerchantOffer(
                id = "custom_${System.currentTimeMillis()}",
                merchantName = preferences.value.userName,
                isVerified = true,
                completionRate = 100.0,
                completedOrders = 1,
                asset = asset,
                fiat = fiat,
                price = price,
                minLimit = minLimit,
                maxLimit = maxLimit,
                availableCrypto = maxLimit / price.coerceAtLeast(0.01),
                paymentMethods = methods.ifEmpty { listOf("Bank Transfer") },
                isUserBuying = isBuy
            )
        )
        _tradeOutcome.value = TradeOutcome(true, "P2P Advertisement Live", "Your $asset/$fiat offer has been published to the marketplace.")
    }

    // ---- EARN ----
    fun subscribeEarn(product: EarnProduct, amount: Double) {
        viewModelScope.launch {
            if (amount < product.minAmount) {
                _tradeOutcome.value = TradeOutcome(false, "Below Minimum", "Minimum subscription is ${product.minAmount} ${product.asset}.")
                return@launch
            }
            val spot = dao.getBalanceById("SPOT_${product.asset}")
                ?: WalletBalanceEntity("SPOT_${product.asset}", "SPOT", product.asset, 0.0)
            if (spot.available < amount) {
                _tradeOutcome.value = TradeOutcome(false, "Insufficient Spot Balance", "Available: ${String.format(Locale.US, "%.4f", spot.available)} ${product.asset}.")
                return@launch
            }
            val earn = dao.getBalanceById("EARN_${product.asset}")
                ?: WalletBalanceEntity("EARN_${product.asset}", "EARN", product.asset, 0.0)
            dao.upsertBalance(spot.copy(available = spot.available - amount))
            dao.upsertBalance(earn.copy(available = earn.available + amount))
            dao.insertEarnSubscription(
                EarnSubscriptionEntity(
                    productId = product.id,
                    asset = product.asset,
                    productType = product.type,
                    aprPercent = product.aprPercent,
                    principal = amount,
                    accruedYield = amount * (product.aprPercent / 100.0) / 365.0,
                    durationDays = product.durationDays,
                    status = "ACTIVE"
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    type = "EARN",
                    asset = product.asset,
                    network = product.type,
                    amount = amount,
                    fee = 0.0,
                    detail = "${product.name} (${product.aprPercent}% APR)",
                    status = "SUCCESS",
                    txHash = "ERN-${System.currentTimeMillis() % 100000}"
                )
            )
            _tradeOutcome.value = TradeOutcome(true, "Subscription Active", "Staked $amount ${product.asset} at ${product.aprPercent}% APR.")
        }
    }

    fun redeemEarn(sub: EarnSubscriptionEntity) {
        viewModelScope.launch {
            dao.updateEarnStatus(sub.id, "REDEEMED")
            val earn = dao.getBalanceById("EARN_${sub.asset}")
                ?: WalletBalanceEntity("EARN_${sub.asset}", "EARN", sub.asset, 0.0)
            val spot = dao.getBalanceById("SPOT_${sub.asset}")
                ?: WalletBalanceEntity("SPOT_${sub.asset}", "SPOT", sub.asset, 0.0)
            dao.upsertBalance(earn.copy(available = (earn.available - sub.principal).coerceAtLeast(0.0)))
            dao.upsertBalance(spot.copy(available = spot.available + sub.principal + sub.accruedYield))
            _tradeOutcome.value = TradeOutcome(
                true,
                "Redemption Complete",
                "Returned ${String.format(Locale.US, "%.4f", sub.principal + sub.accruedYield)} ${sub.asset} to your Spot Wallet."
            )
        }
    }

    // ---- FAVORITES, NOTIFICATIONS, SETTINGS & SECURITY ----
    fun toggleFavorite(symbol: String) {
        viewModelScope.launch {
            if (favorites.value.contains(symbol)) dao.removeFavorite(symbol)
            else dao.addFavorite(FavoriteAssetEntity(symbol))
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { dao.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { dao.markAllNotificationsRead() }
    }

    fun createPriceAlert(symbol: String, targetPrice: Double) {
        viewModelScope.launch {
            dao.insertNotification(
                NotificationEntity(
                    category = "PRICE_ALERT",
                    title = "Price Alert Set · $symbol",
                    body = "You will be notified when $symbol crosses $${String.format(Locale.US, "%,.2f", targetPrice)}."
                )
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDemoMode(isDemo: Boolean) {
        viewModelScope.launch { prefsRepo.setDemoMode(isDemo) }
    }

    fun completeAuth(name: String? = null, email: String? = null) {
        viewModelScope.launch { prefsRepo.completeAuth(name, email) }
    }

    fun logout() {
        viewModelScope.launch { prefsRepo.logout() }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        viewModelScope.launch { prefsRepo.updateProfile(name, email, phone) }
    }

    fun setPinCode(pin: String) {
        viewModelScope.launch { prefsRepo.setPinCode(pin) }
    }

    fun setBiometric(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBiometric(enabled) }
    }

    fun setTwoFactor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTwoFactor(enabled) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch { prefsRepo.setCurrency(currency) }
    }

    fun toggleHideBalances() {
        viewModelScope.launch { prefsRepo.toggleHideBalances() }
    }

    fun updateNotificationPrefs(price: Boolean, orders: Boolean, security: Boolean, promos: Boolean) {
        viewModelScope.launch { prefsRepo.updateNotificationSettings(price, orders, security, promos) }
    }

    fun revokeSession(id: String) {
        _deviceSessions.update { list -> list.filterNot { it.id == id && !it.isCurrent } }
    }

    fun sendSupportMessage(text: String) {
        if (text.isBlank()) return
        _supportChatMessages.update { it + Triple("You", text.trim(), true) }
        viewModelScope.launch {
            delay(700L)
            _supportChatMessages.update {
                it + Triple(
                    "Aurex Concierge",
                    "Thank you for reaching out. Our institutional support specialist has logged ticket #AX-${System.currentTimeMillis() % 9999} and will resolve your request immediately.",
                    false
                )
            }
        }
    }
}
