package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AssetCategory
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexTextField
import com.example.ui.components.ChartDisplayMode
import com.example.ui.components.ChartIndicatorConfig
import com.example.ui.components.DrawingTool
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.MarketActionButton
import com.example.ui.components.OrderBookColumn
import com.example.ui.components.PercentChangePill
import com.example.ui.components.PercentageChipRow
import com.example.ui.components.TradingViewChart
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPrice
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun SpotTradeSection(
    viewModel: AurexViewModel,
    onOpenFullChart: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val balances by viewModel.balances.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val tick by viewModel.tickCount.collectAsStateWithLifecycle()
    val selectedSymGlobal by viewModel.selectedSymbol.collectAsStateWithLifecycle()

    val spotPairs = remember(assets) {
        assets.filter { it.category == AssetCategory.CRYPTO && it.symbol != "USDT" && it.symbol != "USDC" }
    }
    var activeSymbol by remember {
        mutableStateOf(
            if (spotPairs.any { it.symbol == selectedSymGlobal }) selectedSymGlobal else "BTC"
        )
    }
    LaunchedEffect(selectedSymGlobal) {
        if (spotPairs.any { it.symbol == selectedSymGlobal }) activeSymbol = selectedSymGlobal
    }

    val asset = remember(spotPairs, activeSymbol) {
        spotPairs.firstOrNull { it.symbol == activeSymbol } ?: spotPairs.first()
    }

    var isBuy by remember { mutableStateOf(true) }
    var orderType by remember { mutableStateOf("LIMIT") } // MARKET, LIMIT, STOP_LIMIT
    var stopTriggerText by remember(activeSymbol) { mutableStateOf(formatPrice(asset.price * 0.99).replace(",", "")) }
    var priceText by remember(activeSymbol) { mutableStateOf(String.format(Locale.US, "%.2f", asset.price)) }
    var qtyText by remember(activeSymbol) { mutableStateOf("0.05") }
    var selectedPct by remember { mutableStateOf<Int?>(null) }
    var showMiniChart by remember { mutableStateOf(false) }
    var rightPanelTab by remember { mutableIntStateOf(0) } // 0 OrderBook, 1 Recent Trades
    var bottomTab by remember { mutableIntStateOf(0) } // 0 Open Orders, 1 Order History
    var showConfirmDialog by remember { mutableStateOf(false) }

    val usdtAvail = remember(balances) {
        balances.firstOrNull { it.id == "SPOT_USDT" }?.available ?: 0.0
    }
    val coinAvail = remember(balances, activeSymbol) {
        balances.firstOrNull { it.id == "SPOT_$activeSymbol" }?.available ?: 0.0
    }

    val execPrice = if (orderType == "MARKET") asset.price else (priceText.toDoubleOrNull() ?: asset.price)
    val qtyVal = qtyText.toDoubleOrNull() ?: 0.0
    val totalUsdt = execPrice * qtyVal

    val (asks, bids) = remember(asset.price, tick) {
        viewModel.marketEngine.generateOrderBook(asset.price, tick)
    }
    val recentTrades = remember(asset.price, tick) {
        viewModel.marketEngine.generateRecentTrades(asset.price, tick)
    }
    val miniCandles = remember(activeSymbol, asset.price) {
        viewModel.marketEngine.generateCandles(activeSymbol, asset.price, "15m", 30)
    }

    val spotOrders = remember(orders) { orders.filter { it.marketCategory == "SPOT" } }
    val openSpotOrders = remember(spotOrders) { spotOrders.filter { it.status == "OPEN" } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pair Selector Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(spotPairs, key = { it.symbol }) { item ->
                    val selected = item.symbol == activeSymbol
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ext.goldContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (selected) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                activeSymbol = item.symbol
                                priceText = String.format(Locale.US, "%.2f", item.price)
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetBadgeIcon(symbol = item.symbol, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            item.pair,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Live Header with Full Chart & Mini Chart Toggle
        item {
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetBadgeIcon(symbol = asset.symbol, size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(asset.pair, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(formatPrice(asset.price), style = MonoPriceMedium, color = if (asset.change24h >= 0) ext.positive else ext.negative)
                                Spacer(Modifier.width(8.dp))
                                PercentChangePill(changePercent = asset.change24h)
                            }
                        }
                    }
                    Row {
                        IconButton(onClick = { showMiniChart = !showMiniChart }) {
                            Icon(
                                imageVector = if (showMiniChart) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle inline chart",
                                tint = ext.textSecondary
                            )
                        }
                        IconButton(
                            onClick = { onOpenFullChart(asset.symbol) },
                            modifier = Modifier.testTag("spot_open_full_chart")
                        ) {
                            Icon(Icons.Default.CandlestickChart, contentDescription = "Open full screen chart", tint = ext.gold)
                        }
                    }
                }
                if (showMiniChart) {
                    Spacer(Modifier.height(10.dp))
                    TradingViewChart(
                        candles = miniCandles,
                        mode = ChartDisplayMode.CANDLE,
                        indicators = ChartIndicatorConfig(showMa = true, showVolume = true),
                        drawingTool = DrawingTool.NONE,
                        height = 172.dp
                    )
                }
            }
        }

        // Main Split Trade Panel (Order Form + Order Book / Recent Trades)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left: Order Form
                Column(
                    modifier = Modifier.weight(1.22f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Buy / Sell Segmented Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.elevatedSurface)
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("spot_buy_tab")
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isBuy) ext.positive else Color.Transparent)
                                .clickable { isBuy = true }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Buy", style = MaterialTheme.typography.labelMedium, color = if (isBuy) Color.White else ext.textSecondary, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("spot_sell_tab")
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isBuy) ext.negative else Color.Transparent)
                                .clickable { isBuy = false }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Sell", style = MaterialTheme.typography.labelMedium, color = if (!isBuy) Color.White else ext.textSecondary, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Order Type Row: Market / Limit / Stop-Limit
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("MARKET" to "Market", "LIMIT" to "Limit", "STOP_LIMIT" to "Stop-Lmt").forEach { (k, lbl) ->
                            val active = orderType == k
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(7.dp))
                                    .clickable { orderType = k }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else ext.textSecondary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (orderType == "STOP_LIMIT") {
                        AurexTextField(
                            value = stopTriggerText,
                            onValueChange = { stopTriggerText = it },
                            label = "Stop Trigger",
                            suffix = "USDT",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }

                    if (orderType == "MARKET") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ext.elevatedSurface)
                                .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("Market Price (~${formatPrice(asset.price)})", style = MonoPriceSmall, color = ext.textSecondary)
                        }
                    } else {
                        AurexTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = "Price",
                            suffix = "USDT",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }

                    AurexTextField(
                        value = qtyText,
                        onValueChange = {
                            qtyText = it
                            selectedPct = null
                        },
                        label = "Amount",
                        suffix = activeSymbol,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        testTag = "spot_quantity_input"
                    )

                    PercentageChipRow(
                        selectedPct = selectedPct,
                        onSelect = { pct ->
                            selectedPct = pct
                            val frac = pct / 100.0
                            val computedQty = if (isBuy) {
                                (usdtAvail * frac) / execPrice.coerceAtLeast(0.0001)
                            } else {
                                coinAvail * frac
                            }
                            qtyText = String.format(Locale.US, "%.4f", computedQty)
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Avail", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(
                            text = if (isBuy) "${formatCurrency(usdtAvail, "")} USDT"
                            else "${String.format(Locale.US, "%.4f", coinAvail)} $activeSymbol",
                            style = MonoTiny,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(formatCurrency(totalUsdt), style = MonoPriceSmall, color = ext.gold)
                    }

                    MarketActionButton(
                        text = "${if (isBuy) "Buy" else "Sell"} $activeSymbol",
                        isPositive = isBuy,
                        onClick = { showConfirmDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "spot_execute_button"
                    )
                }

                // Right: Live Order Book / Recent Trades
                AurexCard(
                    modifier = Modifier.weight(0.95f),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Book", "Trades").forEachIndexed { idx, lbl ->
                            val active = rightPanelTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) ext.goldContainer else Color.Transparent)
                                    .clickable { rightPanelTab = idx }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else ext.textMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (rightPanelTab == 0) {
                        OrderBookColumn(
                            asks = asks,
                            bids = bids,
                            currentPrice = asset.price,
                            isPricePositive = asset.change24h >= 0,
                            onSelectPrice = { clicked ->
                                if (orderType == "MARKET") orderType = "LIMIT"
                                priceText = String.format(Locale.US, "%.2f", clicked)
                            }
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            recentTrades.take(10).forEach { tr ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        formatPrice(tr.price),
                                        style = MonoTiny,
                                        color = if (tr.isBuy) ext.positive else ext.negative
                                    )
                                    Text(String.format(Locale.US, "%.2f", tr.quantity), style = MonoTiny)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Open Orders / Order History Switcher
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Open Orders (${openSpotOrders.size})", "Order History (${spotOrders.size})").forEachIndexed { idx, lbl ->
                    val active = bottomTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(9.dp))
                            .clickable { bottomTab = idx }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        val listToShow = if (bottomTab == 0) openSpotOrders else spotOrders.take(12)
        if (listToShow.isEmpty()) {
            item {
                AurexCard {
                    Text(
                        if (bottomTab == 0) "No active open spot orders." else "No spot order history yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
            }
        } else {
            items(listToShow, key = { it.id }) { ord ->
                AurexCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    ord.side,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ord.side == "BUY") ext.positive else ext.negative,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("${ord.symbol} · ${ord.orderType}", style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                "Qty ${String.format(Locale.US, "%.4f", ord.quantity)} @ ${formatPrice(ord.price)}",
                                style = MonoTiny,
                                color = ext.textSecondary
                            )
                        }
                        if (ord.status == "OPEN") {
                            TextButton(onClick = { viewModel.cancelSpotOrder(ord) }) {
                                Text("Cancel", color = ext.negative)
                            }
                        } else {
                            Text(
                                ord.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ord.status == "FILLED") ext.positive else ext.textMuted,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Confirm Spot ${if (isBuy) "Buy" else "Sell"} Order") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pair: ${asset.pair}", style = MaterialTheme.typography.bodyMedium)
                    Text("Order Type: $orderType", style = MaterialTheme.typography.bodyMedium)
                    Text("Execution Price: ${formatCurrency(execPrice)}", style = MonoPriceSmall)
                    Text("Quantity: ${String.format(Locale.US, "%.4f", qtyVal)} $activeSymbol", style = MonoPriceSmall)
                    Text("Est. Total: ${formatCurrency(totalUsdt)}", style = MonoPriceMedium, color = ext.gold)
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Confirm Trade",
                    onClick = {
                        showConfirmDialog = false
                        viewModel.executeSpotOrder(activeSymbol, isBuy, orderType, execPrice, qtyVal)
                    },
                    testTag = "spot_confirm_dialog_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }
}
