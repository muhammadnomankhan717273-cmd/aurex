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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexTextField
import com.example.ui.components.MarketActionButton
import com.example.ui.components.PercentChangePill
import com.example.ui.components.PercentageChipRow
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPrice
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FuturesTradeSection(
    viewModel: AurexViewModel,
    onOpenFullChart: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val balances by viewModel.balances.collectAsStateWithLifecycle()
    val positions by viewModel.positions.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val tick by viewModel.tickCount.collectAsStateWithLifecycle()

    var contractTab by remember { mutableIntStateOf(0) } // 0 USDT-M, 1 Coin-M
    val contracts = remember(assets, contractTab) {
        val cat = if (contractTab == 0) AssetCategory.FUTURES_USDTM else AssetCategory.FUTURES_COINM
        assets.filter { it.category == cat }
    }
    var selectedContractSymbol by remember(contractTab) {
        mutableStateOf(contracts.firstOrNull()?.symbol ?: "BTCUSDT")
    }
    val contract = remember(contracts, selectedContractSymbol) {
        contracts.firstOrNull { it.symbol == selectedContractSymbol } ?: contracts.first()
    }

    var marginMode by remember { mutableStateOf("Cross") }
    var leverage by remember { mutableFloatStateOf(20f) }
    var isLong by remember { mutableStateOf(true) }
    var orderType by remember { mutableStateOf("MARKET") } // MARKET, LIMIT, STOP_MARKET
    var limitPriceText by remember(selectedContractSymbol) { mutableStateOf(String.format(Locale.US, "%.2f", contract.price)) }
    var marginInputText by remember { mutableStateOf("500") }
    var tpText by remember { mutableStateOf("") }
    var slText by remember { mutableStateOf("") }
    var selectedPct by remember { mutableStateOf<Int?>(null) }
    var listTab by remember { mutableIntStateOf(0) } // 0 Open Positions, 1 History

    val availMargin = remember(balances) {
        balances.firstOrNull { it.id == "FUTURES_USDT" }?.available ?: 0.0
    }
    val marginVal = marginInputText.toDoubleOrNull() ?: 0.0
    val levInt = leverage.roundToInt().coerceAtLeast(1)
    val entryPrice = if (orderType == "MARKET") contract.price else (limitPriceText.toDoubleOrNull() ?: contract.price)
    val estLiq = if (isLong) {
        entryPrice * (1.0 - (0.92 / levInt))
    } else {
        entryPrice * (1.0 + (0.92 / levInt))
    }.coerceAtLeast(0.01)

    val openFutures = remember(positions) { positions.filter { it.marketCategory == "FUTURES" } }
    val futuresHistory = remember(orders) { orders.filter { it.marketCategory == "FUTURES" } }
    val totalUnrealized = remember(openFutures, assets, tick) {
        openFutures.sumOf { viewModel.computeUnrealizedPnl(it) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // USDT-M / Coin-M Switcher + Contract Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("USDT-M Perpetual", "Coin-M Perpetual").forEachIndexed { idx, lbl ->
                    val active = contractTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(9.dp))
                            .clickable { contractTab = idx }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(contracts, key = { it.symbol }) { item ->
                    val active = item.symbol == selectedContractSymbol
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                selectedContractSymbol = item.symbol
                                limitPriceText = String.format(Locale.US, "%.2f", item.price)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(item.pair, style = MaterialTheme.typography.labelMedium, color = if (active) ext.gold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Contract Mark Price & Funding Rate Card
        item {
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(contract.pair, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mark ${formatPrice(contract.price)}", style = MonoPriceMedium, color = ext.gold)
                            Spacer(Modifier.width(8.dp))
                            PercentChangePill(changePercent = contract.change24h)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Funding / 8h", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text("+${String.format(Locale.US, "%.4f", contract.fundingRate)}%", style = MonoTiny, color = ext.positive)
                        }
                        IconButton(onClick = { onOpenFullChart(contract.symbol) }) {
                            Icon(Icons.Default.CandlestickChart, contentDescription = "Open futures chart", tint = ext.gold)
                        }
                    }
                }
            }
        }

        // Cross/Isolated + Adjustable Leverage Card
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cross", "Isolated").forEach { mode ->
                            val active = marginMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ext.gold else ext.elevatedSurface)
                                    .clickable { marginMode = mode }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(mode, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ext.goldContainer)
                            .border(1.dp, ext.gold.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("${levInt}x Leverage", style = MonoPriceSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Slider(
                    value = leverage,
                    onValueChange = { leverage = it },
                    valueRange = 1f..125f,
                    colors = SliderDefaults.colors(thumbColor = ext.gold, activeTrackColor = ext.gold)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1x", style = MonoTiny, color = ext.textMuted)
                    Text("25x", style = MonoTiny, color = ext.textMuted)
                    Text("50x", style = MonoTiny, color = ext.textMuted)
                    Text("100x", style = MonoTiny, color = ext.textMuted)
                    Text("125x", style = MonoTiny, color = ext.textMuted)
                }
            }
        }

        // Order Ticket (Long/Short, Market/Limit/Stop-Market, TP/SL)
        item {
            AurexCard(contentPadding = PaddingValues(14.dp)) {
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
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isLong) ext.positive else Color.Transparent)
                            .clickable { isLong = true }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Open Long", style = MaterialTheme.typography.labelMedium, color = if (isLong) Color.White else ext.textSecondary, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isLong) ext.negative else Color.Transparent)
                            .clickable { isLong = false }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Open Short", style = MaterialTheme.typography.labelMedium, color = if (!isLong) Color.White else ext.textSecondary, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("MARKET" to "Market", "LIMIT" to "Limit", "STOP_MARKET" to "Stop-Market").forEach { (k, lbl) ->
                        val active = orderType == k
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.goldContainer else ext.elevatedSurface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                .clickable { orderType = k }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else ext.textSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                if (orderType != "MARKET") {
                    AurexTextField(
                        value = limitPriceText,
                        onValueChange = { limitPriceText = it },
                        label = if (orderType == "LIMIT") "Limit Price" else "Trigger Price",
                        suffix = "USDT",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                AurexTextField(
                    value = marginInputText,
                    onValueChange = { marginInputText = it; selectedPct = null },
                    label = "Margin Cost",
                    suffix = "USDT",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    testTag = "futures_margin_input"
                )
                Spacer(Modifier.height(8.dp))
                PercentageChipRow(
                    selectedPct = selectedPct,
                    onSelect = { pct ->
                        selectedPct = pct
                        marginInputText = String.format(Locale.US, "%.2f", availMargin * (pct / 100.0))
                    }
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AurexTextField(
                        value = tpText,
                        onValueChange = { tpText = it },
                        label = "Take Profit",
                        placeholder = "Optional",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    AurexTextField(
                        value = slText,
                        onValueChange = { slText = it },
                        label = "Stop Loss",
                        placeholder = "Optional",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Available Margin", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    Text(formatCurrency(availMargin), style = MonoTiny)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Notional Size (${levInt}x)", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    Text(formatCurrency(marginVal * levInt), style = MonoTiny, color = ext.gold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Est. Liquidation Price", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    Text(formatPrice(estLiq), style = MonoTiny, color = ext.negative)
                }

                Spacer(Modifier.height(12.dp))
                MarketActionButton(
                    text = "${if (isLong) "Buy / Long" else "Sell / Short"} ${contract.symbol} (${levInt}x)",
                    isPositive = isLong,
                    onClick = {
                        viewModel.openFuturesPosition(
                            symbol = contract.symbol,
                            isLong = isLong,
                            marginMode = marginMode,
                            leverage = levInt,
                            orderType = orderType,
                            price = entryPrice,
                            marginUsdt = marginVal,
                            takeProfit = tpText.toDoubleOrNull(),
                            stopLoss = slText.toDoubleOrNull()
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "futures_submit_button"
                )
            }
        }

        // Open Positions & History Switcher + Total Unrealized PnL
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Positions (${openFutures.size})", "History (${futuresHistory.size})").forEachIndexed { idx, lbl ->
                        val active = listTab == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(9.dp))
                                .clickable { listTab = idx }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "uPnL ${if (totalUnrealized >= 0) "+" else ""}${formatCurrency(totalUnrealized)}",
                    style = MonoPriceSmall,
                    color = if (totalUnrealized >= 0) ext.positive else ext.negative
                )
            }
        }

        if (listTab == 0) {
            if (openFutures.isEmpty()) {
                item {
                    AurexCard {
                        Text("No open perpetual positions.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                }
            } else {
                items(openFutures, key = { it.id }) { pos ->
                    val mark = viewModel.getAssetBySymbol(pos.symbol).price
                    val uPnl = viewModel.computeUnrealizedPnl(pos)
                    val roe = if (pos.marginUsed > 0) (uPnl / pos.marginUsed) * 100.0 else 0.0
                    val liq = if (pos.side == "LONG") pos.entryPrice * (1.0 - 0.9 / pos.leverage) else pos.entryPrice * (1.0 + 0.9 / pos.leverage)
                    val marginRatio = ((pos.marginUsed / (availMargin + pos.marginUsed).coerceAtLeast(1.0)) * 18.0).coerceIn(1.2, 88.0)

                    AurexCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (pos.side == "LONG") ext.positiveContainer else ext.negativeContainer)
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        "${pos.side} ${pos.leverage}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pos.side == "LONG") ext.positive else ext.negative,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("${pos.symbol} · ${pos.marginMode}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${if (uPnl >= 0) "+" else ""}${formatCurrency(uPnl)}",
                                    style = MonoPriceSmall,
                                    color = if (uPnl >= 0) ext.positive else ext.negative,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${if (roe >= 0) "+" else ""}${String.format(Locale.US, "%.2f", roe)}% ROE",
                                    style = MonoTiny,
                                    color = if (roe >= 0) ext.positive else ext.negative
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Entry Price", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                Text(formatPrice(pos.entryPrice), style = MonoTiny)
                            }
                            Column {
                                Text("Mark Price", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                Text(formatPrice(mark), style = MonoTiny)
                            }
                            Column {
                                Text("Liq. Price", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                Text(formatPrice(liq), style = MonoTiny, color = ext.negative)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Margin Ratio", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                Text("${String.format(Locale.US, "%.1f", marginRatio)}%", style = MonoTiny, color = ext.gold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { viewModel.closePosition(pos, 0.5) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Partial Close 50%", color = ext.gold)
                            }
                            TextButton(
                                onClick = { viewModel.closePosition(pos, 1.0) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Close Position", color = ext.negative, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(futuresHistory.take(10), key = { it.id }) { ord ->
                AurexCard(contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${ord.side} · ${ord.symbol}", style = MaterialTheme.typography.titleSmall)
                            Text("${ord.orderType} @ ${formatPrice(ord.price)}", style = MonoTiny, color = ext.textSecondary)
                        }
                        Text(
                            if (ord.pnl != 0.0) "rPnL ${if (ord.pnl >= 0) "+" else ""}${formatCurrency(ord.pnl)}" else ord.status,
                            style = MonoPriceSmall,
                            color = if (ord.pnl >= 0) ext.positive else ext.negative
                        )
                    }
                }
            }
        }
    }
}
