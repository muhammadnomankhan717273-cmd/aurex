package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet_balances")
data class WalletBalanceEntity(
    @PrimaryKey val id: String, // e.g. "SPOT_BTC"
    val accountType: String, // SPOT, FUNDING, FUTURES, EARN
    val asset: String,
    val available: Double,
    val locked: Double = 0.0
)

@Entity(tableName = "trade_orders")
data class TradeOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val marketCategory: String, // SPOT, FUTURES, STOCK, FOREX, BINARY
    val symbol: String,
    val side: String, // BUY, SELL, LONG, SHORT, UP, DOWN
    val orderType: String, // MARKET, LIMIT, STOP_LIMIT, STOP_MARKET, BINARY
    val price: Double,
    val quantity: Double,
    val totalValue: Double,
    val status: String, // OPEN, FILLED, CANCELLED, WON, LOST
    val pnl: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "open_positions")
data class OpenPositionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val marketCategory: String, // FUTURES, STOCK, FOREX, BINARY
    val symbol: String,
    val side: String, // LONG, SHORT, BUY, SELL, UP, DOWN
    val marginMode: String = "Cross", // Cross, Isolated, Cash
    val leverage: Int = 1,
    val entryPrice: Double,
    val quantity: Double,
    val marginUsed: Double,
    val takeProfit: Double? = null,
    val stopLoss: Double? = null,
    val payoutPercent: Int = 85,
    val expiresAtMillis: Long = 0L,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // DEPOSIT, WITHDRAWAL, TRANSFER, EARN
    val asset: String,
    val network: String,
    val amount: Double,
    val fee: Double,
    val detail: String,
    val status: String, // PENDING, SUCCESS, FAILED
    val txHash: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "p2p_orders")
data class P2POrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val merchantName: String,
    val asset: String,
    val fiat: String,
    val isBuy: Boolean,
    val fiatAmount: Double,
    val cryptoAmount: Double,
    val unitPrice: Double,
    val paymentMethod: String,
    val status: String, // AWAITING_PAYMENT, PAID, RELEASED, DISPUTED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "p2p_chat_messages")
data class P2PChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val senderName: String,
    val content: String,
    val isMe: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "earn_subscriptions")
data class EarnSubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val asset: String,
    val productType: String, // FLEXIBLE, FIXED, STAKING
    val aprPercent: Double,
    val principal: Double,
    val accruedYield: Double,
    val durationDays: Int,
    val status: String, // ACTIVE, REDEEMED
    val startedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // PRICE_ALERT, ORDER, DEPOSIT, WITHDRAWAL, SECURITY, PROMO
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_assets")
data class FavoriteAssetEntity(
    @PrimaryKey val symbol: String
)
