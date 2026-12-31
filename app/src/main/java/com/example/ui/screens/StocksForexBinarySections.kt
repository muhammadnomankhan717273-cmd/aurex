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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.ForexTier
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexSearchField
import com.example.ui.components.AurexTextField
import com.example.ui.components.ChartDisplayMode
import com.example.ui.components.ChartIndicatorConfig
import com.example.ui.components.DrawingTool
import com.example.ui.components.MarketActionButton
import com.example.ui.components.PercentChangePill
import com.example.ui.components.SectionHeader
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
fun StocksTradeSection(
    viewModel: AurexViewModel,
    onOpenFullChart: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val positions by viewModel.positions.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val tick by viewModel.tickCount.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    val allStocks = remember(assets) { assets.filter { it.category == AssetCategory.STOCK } }
    val filteredStocks = remember(allStocks, query) {
        if (query.isBlank()) allStocks
        else allStocks.filter { it.symbol.contains(query, true) || it.name.contains(query, true) }
    }
    var selectedTicker by remember { mutableStateOf("NVDA") }
    val stock = remember(allStocks, selectedTicker) {
        allStocks.firstOrNull { it.symbol == selectedTicker } ?: allStocks.first()
    }
    val candles = remember(selectedTicker, stock.price) {
        viewModel.marketEngine.generateCandles(selectedTicker, stock.price, "1D", 32)
    }

    var isBuy by remember { mutableStateOf(true) }
    var orderType by remember { mutableStateOf("MARKET") }
    var sharesText by remember { mutableStateOf("5") }
    var limitPriceText by remember(selectedTicker) { mutableStateOf(String.format(Locale.US, "%.2f", stock.price)) }

    val stockHoldings = remember(positions) { positions.filter { it.marketCategory == "STOCK" } }
    val stockOrders = remember(orders) { orders.filter { it.marketCategory == "STOCK" } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // US Market Indices Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("S&P 500", "5,984.20", "+0.82%"),
                    Triple("NASDAQ", "19,214.50", "+1.34%"),
                    Triple("DOW 30", "43,812.10", "+0.41%")
                ).forEach { (idxName, value, chg) ->
                    AurexCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        Text(idxName, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(value, style = MonoPriceSmall, fontWeight = FontWeight.Bold)
                        Text(chg, style = MonoTiny, color = ext.positive)
                    }
                }
            }
        }

        // Stock Search & Selector Chips
        item {
            AurexSearchField(value = query, onValueChange = { query = it }, placeholder = "Search stocks (AAPL, NVDA, TSLA...)")
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredStocks, key = { it.symbol }) { item ->
                    val active = item.symbol == selectedTicker
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                selectedTicker = item.symbol
                                limitPriceText = String.format(Locale.US, "%.2f", item.price)
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetBadgeIcon(symbol = item.symbol, size = 22.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(item.symbol, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Selected Stock Details & Chart
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetBadgeIcon(symbol = stock.symbol, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("${stock.symbol} · ${stock.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(stock.sector, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                        }
                    }
                    IconButton(onClick = { onOpenFullChart(stock.symbol) }) {
                        Icon(Icons.Default.CandlestickChart, contentDescription = "Full stock chart", tint = ext.gold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(formatCurrency(stock.price), style = MonoPriceMedium)
                    PercentChangePill(changePercent = stock.change24h)
                }
                Spacer(Modifier.height(10.dp))
                TradingViewChart(
                    candles = candles,
                    mode = ChartDisplayMode.AREA,
                    indicators = ChartIndicatorConfig(showMa = false, showVolume = false),
                    drawingTool = DrawingTool.NONE,
                    height = 152.dp
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Market Cap", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(stock.marketCap, style = MonoTiny)
                    }
                    Column {
                        Text("P/E Ratio", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(stock.peRatio, style = MonoTiny)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Dividend", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(stock.dividendYield, style = MonoTiny)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(stock.description, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
            }
        }

        // Stock Order Ticket
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "Buy Shares", false to "Sell Shares").forEach { (buyFlag, lbl) ->
                        val active = isBuy == buyFlag
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) (if (buyFlag) ext.positive else ext.negative) else ext.elevatedSurface)
                                .clickable { isBuy = buyFlag }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else ext.textSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("MARKET", "LIMIT").forEach { t ->
                        val active = orderType == t
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.goldContainer else ext.elevatedSurface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                .clickable { orderType = t }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(t, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else ext.textSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (orderType == "LIMIT") {
                    AurexTextField(
                        value = limitPriceText,
                        onValueChange = { limitPriceText = it },
                        label = "Limit Price ($)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Spacer(Modifier.height(8.dp))
                }
                AurexTextField(
                    value = sharesText,
                    onValueChange = { sharesText = it },
                    label = "Shares",
                    suffix = stock.symbol,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                val shares = sharesText.toDoubleOrNull() ?: 0.0
                val execP = if (orderType == "MARKET") stock.price else (limitPriceText.toDoubleOrNull() ?: stock.price)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Estimated Total", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    Text(formatCurrency(shares * execP), style = MonoPriceSmall, color = ext.gold)
                }
                Spacer(Modifier.height(10.dp))
                MarketActionButton(
                    text = "${if (isBuy) "Buy" else "Sell"} ${stock.symbol}",
                    isPositive = isBuy,
                    onClick = { viewModel.executeStockOrder(stock.symbol, isBuy, orderType, execP, shares) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "stock_execute_button"
                )
            }
        }

        // Stock Portfolio Holdings
        item {
            SectionHeader(title = "Stock Portfolio & Holdings (${stockHoldings.size})")
        }
        items(stockHoldings, key = { "stk_${it.id}" }) { holding ->
            val pnl = remember(holding, assets, tick) { viewModel.computeUnrealizedPnl(holding) }
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetBadgeIcon(symbol = holding.symbol, size = 32.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("${holding.symbol} · ${String.format(Locale.US, "%.2f", holding.quantity)} sh", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Avg ${formatCurrency(holding.entryPrice)}", style = MonoTiny, color = ext.textSecondary)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${if (pnl >= 0) "+" else ""}${formatCurrency(pnl)}",
                            style = MonoPriceSmall,
                            color = if (pnl >= 0) ext.positive else ext.negative
                        )
                        TextButton(onClick = { viewModel.closePosition(holding, 1.0) }, contentPadding = PaddingValues(0.dp)) {
                            Text("Sell Holding", style = MaterialTheme.typography.labelSmall, color = ext.gold)
                        }
                    }
                }
            }
        }

        // Stock Market News
        item {
            SectionHeader(title = "Equities Market News")
        }
        items(viewModel.stockNews, key = { it.id }) { news ->
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${news.ticker} · ${news.source}", style = MaterialTheme.typography.labelSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                    Text(news.timeAgo, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                }
                Spacer(Modifier.height(4.dp))
                Text(news.headline, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }

        if (stockOrders.isNotEmpty()) {
            item { SectionHeader(title = "Recent Stock Orders (${stockOrders.size})") }
            items(stockOrders.take(5), key = { "stk_ord_${it.id}" }) { ord ->
                AurexCard(contentPadding = PaddingValues(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${ord.side} ${ord.symbol} · ${String.format(Locale.US, "%.2f", ord.quantity)} sh", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(formatCurrency(ord.totalValue), style = MonoTiny, color = ext.gold)
                    }
                }
            }
        }
    }
}

@Composable
fun ForexTradeSection(
    viewModel: AurexViewModel,
    onOpenFullChart: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val positions by viewModel.positions.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val tick by viewModel.tickCount.collectAsStateWithLifecycle()

    var tier by remember { mutableStateOf(ForexTier.MAJOR) }
    val allForex = remember(assets) { assets.filter { it.category == AssetCategory.FOREX } }
    val tierPairs = remember(allForex, tier) { allForex.filter { it.forexTier == tier } }
    var selectedPair by remember(tier) { mutableStateOf(tierPairs.firstOrNull()?.symbol ?: "EUR/USD") }
    val fx = remember(allForex, selectedPair) { allForex.firstOrNull { it.symbol == selectedPair } ?: allForex.first() }
    val candles = remember(selectedPair, fx.price) {
        viewModel.marketEngine.generateCandles(selectedPair, fx.price, "1H", 34)
    }

    var lotSize by remember { mutableStateOf(0.50) }
    var slText by remember { mutableStateOf("") }
    var tpText by remember { mutableStateOf("") }
    val pipValueUsd = lotSize * 10.0

    val fxPositions = remember(positions) { positions.filter { it.marketCategory == "FOREX" } }
    val fxHistory = remember(orders) { orders.filter { it.marketCategory == "FOREX" } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Major / Minor / Exotic Tier Tabs
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ForexTier.entries.forEach { t ->
                    val active = tier == t
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(9.dp))
                            .clickable { tier = t }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(t.label, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tierPairs, key = { it.symbol }) { pair ->
                    val active = pair.symbol == selectedPair
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedPair = pair.symbol }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetBadgeIcon(symbol = pair.symbol, size = 22.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(pair.symbol, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live Exchange Rate + Spread + Chart
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetBadgeIcon(symbol = fx.symbol, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(fx.symbol, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Spread: ${fx.spreadPips} pips · Leverage 1:50", style = MaterialTheme.typography.labelSmall, color = ext.gold)
                        }
                    }
                    IconButton(onClick = { onOpenFullChart(fx.symbol) }) {
                        Icon(Icons.Default.CandlestickChart, contentDescription = "Full forex chart", tint = ext.gold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("SELL (BID)", style = MaterialTheme.typography.labelSmall, color = ext.negative)
                        Text(String.format(Locale.US, "%.4f", fx.price - 0.0001), style = MonoPriceMedium, color = ext.negative)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BUY (ASK)", style = MaterialTheme.typography.labelSmall, color = ext.positive)
                        Text(String.format(Locale.US, "%.4f", fx.price + 0.0001), style = MonoPriceMedium, color = ext.positive)
                    }
                }
                Spacer(Modifier.height(10.dp))
                TradingViewChart(
                    candles = candles,
                    mode = ChartDisplayMode.CANDLE,
                    indicators = ChartIndicatorConfig(showMa = true, showVolume = false),
                    drawingTool = DrawingTool.NONE,
                    height = 160.dp
                )
            }
        }

        // Lot Size + Pip Calculator + SL/TP Execution Card
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
                Text("Lot Size & Pip Calculator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.01, 0.10, 0.50, 1.00, 2.00).forEach { lot ->
                        val active = lotSize == lot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.gold else ext.elevatedSurface)
                                .clickable { lotSize = lot }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(String.format(Locale.US, "%.2f", lot), style = MonoTiny, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.elevatedSurface)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Value / Pip", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(formatCurrency(pipValueUsd), style = MonoPriceSmall, color = ext.gold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Req. Margin (1:50)", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(formatCurrency(lotSize * 2000.0), style = MonoPriceSmall)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AurexTextField(
                        value = slText,
                        onValueChange = { slText = it },
                        label = "Stop Loss",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    AurexTextField(
                        value = tpText,
                        onValueChange = { tpText = it },
                        label = "Take Profit",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MarketActionButton(
                        text = "SELL ${fx.symbol}",
                        isPositive = false,
                        onClick = { viewModel.openForexPosition(fx.symbol, false, lotSize, fx.price, slText.toDoubleOrNull(), tpText.toDoubleOrNull()) },
                        modifier = Modifier.weight(1f),
                        testTag = "forex_sell_button"
                    )
                    MarketActionButton(
                        text = "BUY ${fx.symbol}",
                        isPositive = true,
                        onClick = { viewModel.openForexPosition(fx.symbol, true, lotSize, fx.price, slText.toDoubleOrNull(), tpText.toDoubleOrNull()) },
                        modifier = Modifier.weight(1f),
                        testTag = "forex_buy_button"
                    )
                }
            }
        }

        // Open FX Positions
        item { SectionHeader(title = "Open Forex Positions (${fxPositions.size})") }
        items(fxPositions, key = { "fx_${it.id}" }) { pos ->
            val pnl = remember(pos, assets, tick) { viewModel.computeUnrealizedPnl(pos) }
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${pos.side} ${pos.symbol} · ${String.format(Locale.US, "%.2f", pos.quantity)} lots", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Entry ${String.format(Locale.US, "%.4f", pos.entryPrice)}", style = MonoTiny, color = ext.textSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${if (pnl >= 0) "+" else ""}${formatCurrency(pnl)}",
                            style = MonoPriceSmall,
                            color = if (pnl >= 0) ext.positive else ext.negative
                        )
                        TextButton(onClick = { viewModel.closePosition(pos, 1.0) }) {
                            Text("Close", color = ext.negative)
                        }
                    }
                }
            }
        }

        if (fxHistory.isNotEmpty()) {
            item { SectionHeader(title = "Forex History (${fxHistory.size})") }
            items(fxHistory.take(5), key = { "fxh_${it.id}" }) { ord ->
                AurexCard(contentPadding = PaddingValues(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${ord.side} ${ord.symbol} (${String.format(Locale.US, "%.2f", ord.quantity)} lots)", style = MaterialTheme.typography.bodySmall)
                        Text(String.format(Locale.US, "%.4f", ord.price), style = MonoTiny, color = ext.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun BinaryTradeSection(
    viewModel: AurexViewModel,
    onOpenFullChart: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val positions by viewModel.positions.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val now by viewModel.clockNow.collectAsStateWithLifecycle()

    val binarySymbols = listOf("BTC", "ETH", "SOL", "EUR/USD", "GBP/USD")
    var selectedSym by remember { mutableStateOf("BTC") }
    val asset = remember(assets, selectedSym) { viewModel.getAssetBySymbol(selectedSym) }
    val candles = remember(selectedSym, asset.price) {
        viewModel.marketEngine.generateCandles(selectedSym, asset.price, "1m", 32)
    }

    var durationSec by remember { mutableIntStateOf(30) }
    var stake by remember { mutableStateOf(100.0) }
    val payoutPct = when (durationSec) {
        30 -> 88
        60 -> 85
        180 -> 83
        else -> 81
    }

    val activeBinaries = remember(positions) { positions.filter { it.marketCategory == "BINARY" } }
    val binaryHistory = remember(orders) { orders.filter { it.marketCategory == "BINARY" } }
    val activeStrike = activeBinaries.firstOrNull { it.symbol == selectedSym }?.entryPrice

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Explicit Simulated vs Real Environment Card
        item {
            AurexCard(useGoldGradient = prefs.isDemoMode, contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (prefs.isDemoMode) "SIMULATED DEMO ACCOUNT" else "REAL-MONEY ACCOUNT (LOCKED)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (prefs.isDemoMode) ext.gold else ext.negative,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (prefs.isDemoMode) "Practice fixed-time contracts risk-free with virtual funds."
                            else "Real-money binary trading is restricted. Switch back to Demo to place contracts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                    TextButton(onClick = { viewModel.setDemoMode(!prefs.isDemoMode) }) {
                        Text(if (prefs.isDemoMode) "Real Preview" else "Use Demo", color = ext.gold)
                    }
                }
            }
        }

        // Asset Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(binarySymbols) { sym ->
                    val active = sym == selectedSym
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedSym = sym }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetBadgeIcon(symbol = sym, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("$sym · $payoutPct%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live Binary Chart with Strike Line
        item {
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${asset.name} (${asset.symbol})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(formatPrice(asset.price), style = MonoPriceMedium, color = ext.gold)
                    }
                    IconButton(onClick = { onOpenFullChart(asset.symbol) }) {
                        Icon(Icons.Default.CandlestickChart, contentDescription = "Expand binary chart", tint = ext.gold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TradingViewChart(
                    candles = candles,
                    mode = ChartDisplayMode.AREA,
                    indicators = ChartIndicatorConfig(showMa = false, showVolume = false),
                    drawingTool = DrawingTool.NONE,
                    strikePrice = activeStrike,
                    height = 172.dp
                )
            }
        }

        // Duration, Investment, Payout & UP/DOWN Buttons
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
                Text("Trade Duration", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(30 to "30s", 60 to "1m", 180 to "3m", 300 to "5m", 900 to "15m").forEach { (sec, lbl) ->
                        val active = durationSec == sec
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.gold else ext.elevatedSurface)
                                .clickable { durationSec = sec }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, style = MonoTiny, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Investment Amount", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(25.0, 50.0, 100.0, 250.0, 500.0).forEach { amt ->
                        val active = stake == amt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.goldContainer else ext.elevatedSurface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                .clickable { stake = amt }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$${amt.toInt()}", style = MonoTiny, color = if (active) ext.gold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.elevatedSurface)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Expected Payout", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text("+$payoutPct%", style = MonoPriceSmall, color = ext.positive, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Est. Return", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(formatCurrency(stake * (1.0 + payoutPct / 100.0)), style = MonoPriceSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MarketActionButton(
                        text = "UP (CALL) ▲",
                        isPositive = true,
                        onClick = { viewModel.placeBinaryOption(selectedSym, true, stake, durationSec, payoutPct) },
                        modifier = Modifier.weight(1f),
                        testTag = "binary_up_button"
                    )
                    MarketActionButton(
                        text = "DOWN (PUT) ▼",
                        isPositive = false,
                        onClick = { viewModel.placeBinaryOption(selectedSym, false, stake, durationSec, payoutPct) },
                        modifier = Modifier.weight(1f),
                        testTag = "binary_down_button"
                    )
                }
            }
        }

        // Active Countdown Contracts
        if (activeBinaries.isNotEmpty()) {
            item { SectionHeader(title = "Active Binary Trades (${activeBinaries.size})") }
            items(activeBinaries, key = { "bin_${it.id}" }) { trade ->
                val remaining = ((trade.expiresAtMillis - now) / 1000L).coerceAtLeast(0L)
                val live = viewModel.getAssetBySymbol(trade.symbol).price
                val currentlyWinning = if (trade.side == "UP") live >= trade.entryPrice else live <= trade.entryPrice
                AurexCard(useGoldGradient = true, contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${trade.side} ${trade.symbol} · ${formatCurrency(trade.marginUsed)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Strike ${formatPrice(trade.entryPrice)} → Now ${formatPrice(live)}", style = MonoTiny, color = ext.textSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = ext.gold, modifier = Modifier.padding(end = 4.dp))
                            Text("${remaining}s", style = MonoPriceMedium, color = if (currentlyWinning) ext.positive else ext.negative)
                        }
                    }
                }
            }
        }

        // Binary Settlement History
        item { SectionHeader(title = "Binary Settlement History (${binaryHistory.size})") }
        if (binaryHistory.isEmpty()) {
            item {
                AurexCard {
                    Text("Place an UP or DOWN contract above to track real-time countdown settlement and results.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                }
            }
        } else {
            items(binaryHistory.take(10), key = { "binh_${it.id}" }) { ord ->
                val won = ord.status == "WON"
                AurexCard(contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${ord.side} ${ord.symbol} · ${ord.status}", style = MaterialTheme.typography.titleSmall, color = if (won) ext.positive else ext.negative, fontWeight = FontWeight.Bold)
                            Text("Stake ${formatCurrency(ord.quantity)} · Close ${formatPrice(ord.price)}", style = MonoTiny, color = ext.textSecondary)
                        }
                        Text(
                            "${if (ord.pnl >= 0) "+" else ""}${formatCurrency(ord.pnl)}",
                            style = MonoPriceSmall,
                            color = if (ord.pnl >= 0) ext.positive else ext.negative,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
