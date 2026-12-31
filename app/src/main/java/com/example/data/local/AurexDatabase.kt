package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AurexDao {
    // Wallets
    @Query("SELECT * FROM wallet_balances ORDER BY accountType, asset")
    fun observeBalances(): Flow<List<WalletBalanceEntity>>

    @Query("SELECT * FROM wallet_balances WHERE id = :id LIMIT 1")
    suspend fun getBalanceById(id: String): WalletBalanceEntity?

    @Query("SELECT COUNT(*) FROM wallet_balances")
    suspend fun countBalances(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBalance(balance: WalletBalanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBalances(balances: List<WalletBalanceEntity>)

    // Orders
    @Query("SELECT * FROM trade_orders ORDER BY timestamp DESC")
    fun observeOrders(): Flow<List<TradeOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: TradeOrderEntity): Long

    @Query("UPDATE trade_orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Long, status: String)

    // Positions
    @Query("SELECT * FROM open_positions ORDER BY timestamp DESC")
    fun observePositions(): Flow<List<OpenPositionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosition(position: OpenPositionEntity): Long

    @Update
    suspend fun updatePosition(position: OpenPositionEntity)

    @Query("DELETE FROM open_positions WHERE id = :id")
    suspend fun deletePosition(id: Long)

    // Wallet Transactions
    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC")
    fun observeTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity): Long

    @Query("UPDATE wallet_transactions SET status = :status WHERE id = :id")
    suspend fun updateTransactionStatus(id: Long, status: String)

    // P2P Orders & Chat
    @Query("SELECT * FROM p2p_orders ORDER BY createdAt DESC")
    fun observeP2POrders(): Flow<List<P2POrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertP2POrder(order: P2POrderEntity): Long

    @Query("UPDATE p2p_orders SET status = :status WHERE id = :id")
    suspend fun updateP2POrderStatus(id: Long, status: String)

    @Query("SELECT * FROM p2p_chat_messages WHERE orderId = :orderId ORDER BY timestamp ASC")
    fun observeP2PChat(orderId: Long): Flow<List<P2PChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertP2PMessage(message: P2PChatMessageEntity): Long

    // Earn
    @Query("SELECT * FROM earn_subscriptions ORDER BY startedAt DESC")
    fun observeEarnSubscriptions(): Flow<List<EarnSubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarnSubscription(sub: EarnSubscriptionEntity): Long

    @Query("UPDATE earn_subscriptions SET status = :status WHERE id = :id")
    suspend fun updateEarnStatus(id: Long, status: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // Favorites
    @Query("SELECT * FROM favorite_assets")
    fun observeFavorites(): Flow<List<FavoriteAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(fav: FavoriteAssetEntity)

    @Query("DELETE FROM favorite_assets WHERE symbol = :symbol")
    suspend fun removeFavorite(symbol: String)
}

@Database(
    entities = [
        WalletBalanceEntity::class,
        TradeOrderEntity::class,
        OpenPositionEntity::class,
        WalletTransactionEntity::class,
        P2POrderEntity::class,
        P2PChatMessageEntity::class,
        EarnSubscriptionEntity::class,
        NotificationEntity::class,
        FavoriteAssetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AurexDatabase : RoomDatabase() {
    abstract fun aurexDao(): AurexDao

    companion object {
        @Volatile
        private var INSTANCE: AurexDatabase? = null

        fun getInstance(context: Context): AurexDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AurexDatabase::class.java,
                    "aurex_trade.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}

suspend fun seedInitialPortfolioIfNeeded(dao: AurexDao) {
    if (dao.countBalances() > 0) return

    val now = System.currentTimeMillis()
    dao.upsertBalances(
        listOf(
            // Spot Wallet
            WalletBalanceEntity("SPOT_USDT", "SPOT", "USDT", 42850.50, 1250.0),
            WalletBalanceEntity("SPOT_BTC", "SPOT", "BTC", 0.6425, 0.05),
            WalletBalanceEntity("SPOT_ETH", "SPOT", "ETH", 5.840, 0.0),
            WalletBalanceEntity("SPOT_SOL", "SPOT", "SOL", 48.20, 0.0),
            WalletBalanceEntity("SPOT_BNB", "SPOT", "BNB", 14.50, 0.0),
            WalletBalanceEntity("SPOT_XRP", "SPOT", "XRP", 3200.0, 0.0),
            WalletBalanceEntity("SPOT_USDC", "SPOT", "USDC", 6500.0, 0.0),
            // Funding Wallet (P2P / Payments)
            WalletBalanceEntity("FUNDING_USDT", "FUNDING", "USDT", 8400.0, 0.0),
            WalletBalanceEntity("FUNDING_BTC", "FUNDING", "BTC", 0.045, 0.0),
            // Futures Margin Wallet
            WalletBalanceEntity("FUTURES_USDT", "FUTURES", "USDT", 18500.0, 2150.0),
            // Earn Yield Wallet
            WalletBalanceEntity("EARN_USDT", "EARN", "USDT", 10000.0, 0.0),
            WalletBalanceEntity("EARN_ETH", "EARN", "ETH", 2.50, 0.0),
            WalletBalanceEntity("EARN_SOL", "EARN", "SOL", 30.0, 0.0)
        )
    )

    // Favorites
    listOf("BTC", "ETH", "SOL", "BNB", "AAPL", "NVDA", "EUR/USD").forEach {
        dao.addFavorite(FavoriteAssetEntity(it))
    }

    // Seed Orders
    dao.insertOrder(
        TradeOrderEntity(
            marketCategory = "SPOT",
            symbol = "BTC/USDT",
            side = "BUY",
            orderType = "LIMIT",
            price = 91800.0,
            quantity = 0.04,
            totalValue = 3672.0,
            status = "OPEN",
            timestamp = now - 1800_000L
        )
    )
    dao.insertOrder(
        TradeOrderEntity(
            marketCategory = "SPOT",
            symbol = "ETH/USDT",
            side = "BUY",
            orderType = "MARKET",
            price = 3420.50,
            quantity = 1.5,
            totalValue = 5130.75,
            status = "FILLED",
            timestamp = now - 14_400_000L
        )
    )
    dao.insertOrder(
        TradeOrderEntity(
            marketCategory = "STOCK",
            symbol = "NVDA",
            side = "BUY",
            orderType = "MARKET",
            price = 138.40,
            quantity = 25.0,
            totalValue = 3460.0,
            status = "FILLED",
            timestamp = now - 42_000_000L
        )
    )

    // Seed Open Positions (Futures, Stocks, Forex)
    dao.insertPosition(
        OpenPositionEntity(
            marketCategory = "FUTURES",
            symbol = "BTCUSDT",
            side = "LONG",
            marginMode = "Cross",
            leverage = 20,
            entryPrice = 93420.0,
            quantity = 0.35,
            marginUsed = 1634.85,
            takeProfit = 98500.0,
            stopLoss = 91000.0,
            timestamp = now - 7_200_000L
        )
    )
    dao.insertPosition(
        OpenPositionEntity(
            marketCategory = "FUTURES",
            symbol = "ETHUSDT",
            side = "SHORT",
            marginMode = "Isolated",
            leverage = 10,
            entryPrice = 3495.0,
            quantity = 1.8,
            marginUsed = 629.10,
            takeProfit = 3280.0,
            stopLoss = 3620.0,
            timestamp = now - 10_800_000L
        )
    )
    dao.insertPosition(
        OpenPositionEntity(
            marketCategory = "STOCK",
            symbol = "AAPL",
            side = "BUY",
            marginMode = "Cash",
            leverage = 1,
            entryPrice = 224.80,
            quantity = 20.0,
            marginUsed = 4496.0,
            timestamp = now - 86_400_000L
        )
    )
    dao.insertPosition(
        OpenPositionEntity(
            marketCategory = "STOCK",
            symbol = "NVDA",
            side = "BUY",
            marginMode = "Cash",
            leverage = 1,
            entryPrice = 136.20,
            quantity = 35.0,
            marginUsed = 4767.0,
            timestamp = now - 172_800_000L
        )
    )
    dao.insertPosition(
        OpenPositionEntity(
            marketCategory = "FOREX",
            symbol = "EUR/USD",
            side = "BUY",
            marginMode = "Cross",
            leverage = 50,
            entryPrice = 1.0824,
            quantity = 0.50, // lots
            marginUsed = 1082.40,
            takeProfit = 1.0920,
            stopLoss = 1.0760,
            timestamp = now - 5_400_000L
        )
    )

    // Seed Transactions
    dao.insertTransaction(
        WalletTransactionEntity(
            type = "DEPOSIT",
            asset = "USDT",
            network = "TRC20",
            amount = 25000.0,
            fee = 0.0,
            detail = "External Wallet Deposit",
            status = "SUCCESS",
            txHash = "0x9f4a...7c21b8",
            timestamp = now - 36_000_000L
        )
    )
    dao.insertTransaction(
        WalletTransactionEntity(
            type = "TRANSFER",
            asset = "USDT",
            network = "Internal",
            amount = 5000.0,
            fee = 0.0,
            detail = "Spot → Futures Wallet",
            status = "SUCCESS",
            txHash = "INT-849201",
            timestamp = now - 21_600_000L
        )
    )
    dao.insertTransaction(
        WalletTransactionEntity(
            type = "WITHDRAWAL",
            asset = "BTC",
            network = "BTC",
            amount = 0.12,
            fee = 0.0002,
            detail = "bc1q9x...k7m2p",
            status = "SUCCESS",
            txHash = "3b8e...91a0f4",
            timestamp = now - 90_000_000L
        )
    )

    // Seed Earn Subscriptions
    dao.insertEarnSubscription(
        EarnSubscriptionEntity(
            productId = "earn_usdt_flex",
            asset = "USDT",
            productType = "FLEXIBLE",
            aprPercent = 8.40,
            principal = 10000.0,
            accruedYield = 46.85,
            durationDays = 0,
            status = "ACTIVE",
            startedAt = now - 1_728_000_000L
        )
    )
    dao.insertEarnSubscription(
        EarnSubscriptionEntity(
            productId = "earn_sol_stake",
            asset = "SOL",
            productType = "STAKING",
            aprPercent = 7.65,
            principal = 30.0,
            accruedYield = 0.42,
            durationDays = 30,
            status = "ACTIVE",
            startedAt = now - 864_000_000L
        )
    )

    // Seed P2P Order + Chat
    val p2pId = dao.insertP2POrder(
        P2POrderEntity(
            merchantName = "Aurelia Desk OTC",
            asset = "USDT",
            fiat = "USD",
            isBuy = true,
            fiatAmount = 1500.0,
            cryptoAmount = 1497.0,
            unitPrice = 1.002,
            paymentMethod = "Bank Transfer",
            status = "RELEASED",
            createdAt = now - 64_800_000L
        )
    )
    dao.insertP2PMessage(
        P2PChatMessageEntity(
            orderId = p2pId,
            senderName = "Aurelia Desk OTC",
            content = "Hello! Please include order reference #AX-9012 in your wire memo.",
            isMe = false,
            timestamp = now - 64_700_000L
        )
    )
    dao.insertP2PMessage(
        P2PChatMessageEntity(
            orderId = p2pId,
            senderName = "You",
            content = "Payment sent via instant bank transfer. Receipt uploaded.",
            isMe = true,
            timestamp = now - 64_500_000L
        )
    )

    // Seed Notifications
    dao.insertNotification(
        NotificationEntity(
            category = "PRICE_ALERT",
            title = "BTC/USDT Crossed $94,000",
            body = "Bitcoin broke above your watched resistance level with rising 24h volume.",
            isRead = false,
            timestamp = now - 900_000L
        )
    )
    dao.insertNotification(
        NotificationEntity(
            category = "ORDER",
            title = "Spot Order Filled · ETH/USDT",
            body = "Bought 1.50 ETH at $3,420.50 via Market execution.",
            isRead = false,
            timestamp = now - 14_400_000L
        )
    )
    dao.insertNotification(
        NotificationEntity(
            category = "DEPOSIT",
            title = "Deposit Confirmed · 25,000 USDT",
            body = "TRC20 network deposit credited to your Spot Wallet.",
            isRead = true,
            timestamp = now - 36_000_000L
        )
    )
    dao.insertNotification(
        NotificationEntity(
            category = "SECURITY",
            title = "New Login Authorized",
            body = "Verified login from Android Flagship · Biometric protection active.",
            isRead = true,
            timestamp = now - 54_000_000L
        )
    )
    dao.insertNotification(
        NotificationEntity(
            category = "PROMO",
            title = "Zero Maker Fees on USDT-M Futures",
            body = "Trade BTCUSDT & ETHUSDT perpetual contracts with 0.00% maker fee tier.",
            isRead = false,
            timestamp = now - 82_000_000L
        )
    )
}
