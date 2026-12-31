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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AssetCategory
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexTopBar
import com.example.ui.components.ChartDisplayMode
import com.example.ui.components.ChartIndicatorConfig
import com.example.ui.components.DrawingTool
import com.example.ui.components.MarketActionButton
import com.example.ui.components.PercentChangePill
import com.example.ui.components.TradingViewChart
import com.example.ui.components.formatPrice
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceLarge
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun AdvancedChartScreen(
    symbol: String,
    viewModel: AurexViewModel,
    onBack: () -> Unit,
    onTradeAsset: (mode: String, symbol: String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val asset = remember(assets, symbol) { viewModel.getAssetBySymbol(symbol) }
    val isFav = favorites.contains(asset.symbol)

    var timeframe by remember { mutableStateOf("15m") }
    var chartMode by remember { mutableStateOf(ChartDisplayMode.CANDLE) }
    var drawingTool by remember { mutableStateOf(DrawingTool.NONE) }
    var indicators by remember {
        mutableStateOf(
            ChartIndicatorConfig(
                showMa = true,
                showBollinger = false,
                showVolume = true,
                showRsi = true,
                showMacd = false,
                showGrid = true
            )
        )
    }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val timeframes = listOf("1m", "5m", "15m", "30m", "1H", "4H", "1D", "1W")
    val candles = remember(asset.symbol, asset.price, timeframe) {
        viewModel.marketEngine.generateCandles(asset.symbol, asset.price, timeframe, 52)
    }

    val targetTradeMode = when (asset.category) {
        AssetCategory.CRYPTO -> "SPOT"
        AssetCategory.FUTURES_USDTM, AssetCategory.FUTURES_COINM -> "FUTURES"
        AssetCategory.STOCK -> "STOCKS"
        AssetCategory.FOREX -> "FOREX"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AurexTopBar(
            title = asset.pair,
            subtitle = "${asset.name} · Advanced Terminal",
            onBack = onBack,
            actions = {
                IconButton(onClick = { viewModel.toggleFavorite(asset.symbol) }) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Favorite",
                        tint = ext.gold
                    )
                }
                IconButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier.testTag("chart_settings_button")
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "Chart settings", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live Price & 24h High / Low / Volume Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            formatPrice(asset.price),
                            style = MonoPriceLarge,
                            color = if (asset.change24h >= 0) ext.positive else ext.negative
                        )
                        Spacer(Modifier.height(4.dp))
                        PercentChangePill(changePercent = asset.change24h)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("24h High  ${formatPrice(asset.high24h)}", style = MonoTiny, color = ext.textSecondary)
                        Text("24h Low   ${formatPrice(asset.low24h)}", style = MonoTiny, color = ext.textSecondary)
                        Text("24h Vol   ${String.format(Locale.US, "%.1fM", asset.volume24h / 1_000_000.0)}", style = MonoTiny, color = ext.gold)
                    }
                }
            }

            // Chart Type Selector (Candles / Line / Area / Depth)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChartDisplayMode.entries.forEach { mode ->
                        val active = chartMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                .clickable { chartMode = mode }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Timeframes Strip: 1m, 5m, 15m, 30m, 1H, 4H, 1D, 1W
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(timeframes) { tf ->
                        val active = timeframe == tf
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                .clickable { timeframe = tf }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(tf, style = MonoTiny, color = if (active) ext.gold else ext.textSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Full Interactive Chart Canvas + Sub-panes (Volume, RSI, MACD)
            item {
                TradingViewChart(
                    candles = candles,
                    mode = chartMode,
                    indicators = indicators,
                    drawingTool = drawingTool,
                    height = 310.dp
                )
            }

            // Technical Indicators Bar
            item {
                AurexCard(contentPadding = PaddingValues(12.dp)) {
                    Text("Technical Indicators", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val chips = listOf(
                            Triple("MA(7/20)", indicators.showMa) { indicators = indicators.copy(showMa = !indicators.showMa) },
                            Triple("BOLL", indicators.showBollinger) { indicators = indicators.copy(showBollinger = !indicators.showBollinger) },
                            Triple("VOL", indicators.showVolume) { indicators = indicators.copy(showVolume = !indicators.showVolume) },
                            Triple("RSI(14)", indicators.showRsi) { indicators = indicators.copy(showRsi = !indicators.showRsi) },
                            Triple("MACD", indicators.showMacd) { indicators = indicators.copy(showMacd = !indicators.showMacd) }
                        )
                        items(chips) { (label, active, onToggle) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ext.gold else ext.elevatedSurface)
                                    .clickable(onClick = onToggle)
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(label, style = MonoTiny, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Drawing Tools (Tap or drag on chart)", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(DrawingTool.entries) { tool ->
                            val active = drawingTool == tool
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ext.goldContainer else ext.elevatedSurface)
                                    .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                    .clickable { drawingTool = tool }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(tool.label, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Sticky Buy / Sell Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, ext.cardBorder)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MarketActionButton(
                text = "Buy / Long",
                isPositive = true,
                onClick = { onTradeAsset(targetTradeMode, asset.symbol) },
                modifier = Modifier.weight(1f),
                testTag = "chart_buy_button"
            )
            MarketActionButton(
                text = "Sell / Short",
                isPositive = false,
                onClick = { onTradeAsset(targetTradeMode, asset.symbol) },
                modifier = Modifier.weight(1f),
                testTag = "chart_sell_button"
            )
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Chart Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChartSettingToggle("Show Price Grid", indicators.showGrid) {
                        indicators = indicators.copy(showGrid = it)
                    }
                    ChartSettingToggle("Show Volume Histogram", indicators.showVolume) {
                        indicators = indicators.copy(showVolume = it)
                    }
                    ChartSettingToggle("Moving Averages (MA7 / MA20)", indicators.showMa) {
                        indicators = indicators.copy(showMa = it)
                    }
                    ChartSettingToggle("Bollinger Bands (20, 2)", indicators.showBollinger) {
                        indicators = indicators.copy(showBollinger = it)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("Done", color = ext.gold) }
            }
        )
    }
}

@Composable
private fun ChartSettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val ext = AurexThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = ext.gold)
        )
    }
}
