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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AssetCategory
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexSearchField
import com.example.ui.components.AurexTopBar
import com.example.ui.components.ChartDisplayMode
import com.example.ui.components.ChartIndicatorConfig
import com.example.ui.components.DrawingTool
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MarketActionButton
import com.example.ui.components.MiniSparkline
import com.example.ui.components.PercentChangePill
import com.example.ui.components.TradingViewChart
import com.example.ui.components.formatPrice
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceLarge
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun MarketsScreen(
    viewModel: AurexViewModel,
    onOpenCoinDetail: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf("ALL") }
    var sortBy by remember { mutableStateOf("VOL") } // VOL, CHG, PRICE

    val tabs = listOf(
        "ALL" to "All Crypto",
        "FAV" to "Favorites",
        "TRENDING" to "Trending",
        "GAINERS" to "Top Gainers",
        "LOSERS" to "Top Losers",
        "NEW" to "New",
        "STOCKS" to "Stocks",
        "FOREX" to "Forex",
        "FUTURES" to "Futures"
    )

    val filtered = remember(assets, favorites, filterTab, searchQuery, sortBy) {
        val base = when (filterTab) {
            "ALL" -> assets.filter { it.category == AssetCategory.CRYPTO }
            "FAV" -> assets.filter { favorites.contains(it.symbol) }
            "TRENDING" -> assets.filter { it.isTrending }
            "GAINERS" -> assets.filter { it.category == AssetCategory.CRYPTO }.sortedByDescending { it.change24h }
            "LOSERS" -> assets.filter { it.category == AssetCategory.CRYPTO }.sortedBy { it.change24h }
            "NEW" -> assets.filter { it.isNewListing }
            "STOCKS" -> assets.filter { it.category == AssetCategory.STOCK }
            "FOREX" -> assets.filter { it.category == AssetCategory.FOREX }
            "FUTURES" -> assets.filter { it.category == AssetCategory.FUTURES_USDTM || it.category == AssetCategory.FUTURES_COINM }
            else -> assets
        }
        val searched = if (searchQuery.isBlank()) base else base.filter {
            it.symbol.contains(searchQuery, true) || it.name.contains(searchQuery, true) || it.pair.contains(searchQuery, true)
        }
        if (filterTab == "GAINERS" || filterTab == "LOSERS") searched else when (sortBy) {
            "CHG" -> searched.sortedByDescending { it.change24h }
            "PRICE" -> searched.sortedByDescending { it.price }
            else -> searched.sortedByDescending { it.volume24h }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text("Markets & Discovery", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            AurexSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search BTC, ETH, NVDA, EUR/USD...",
                testTag = "markets_search_input"
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { (key, label) ->
                val active = filterTab == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                        .clickable { filterTab = key }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Sort Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${filtered.size} instruments", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("VOL" to "Volume", "CHG" to "24h %", "PRICE" to "Price").forEach { (k, lbl) ->
                    val active = sortBy == k
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) ext.gold else ext.textSecondary,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { sortBy = k }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.SearchOff,
                title = "No Instruments Found",
                subtitle = "Try another keyword or clear your market filter."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { "${it.category}_${it.symbol}" }) { asset ->
                    val isFav = favorites.contains(asset.symbol)
                    AurexCard(
                        onClick = { onOpenCoinDetail(asset.symbol) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.3f)) {
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(asset.symbol) }
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (isFav) ext.gold else ext.textMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                AssetBadgeIcon(symbol = asset.symbol, size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(asset.pair, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (asset.marketCap.isNotEmpty()) "MCap ${asset.marketCap}" else asset.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            MiniSparkline(
                                points = asset.sparkline,
                                isPositive = asset.change24h >= 0,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatPrice(asset.price), style = MonoPriceMedium)
                                Spacer(Modifier.height(2.dp))
                                PercentChangePill(changePercent = asset.change24h)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CoinDetailScreen(
    symbol: String,
    viewModel: AurexViewModel,
    onBack: () -> Unit,
    onOpenFullChart: (String) -> Unit,
    onTradeAsset: (mode: String, symbol: String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val asset = remember(assets, symbol) { viewModel.getAssetBySymbol(symbol) }
    val isFav = favorites.contains(asset.symbol)

    var timeframe by remember { mutableStateOf("1D") }
    val candles = remember(asset.symbol, asset.price, timeframe) {
        viewModel.marketEngine.generateCandles(asset.symbol, asset.price, timeframe, 38)
    }

    val tradeMode = when (asset.category) {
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
            title = asset.name,
            subtitle = "${asset.pair} · ${asset.category.label}",
            onBack = onBack,
            actions = {
                IconButton(onClick = { viewModel.toggleFavorite(asset.symbol) }) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Favorite coin",
                        tint = ext.gold
                    )
                }
                IconButton(onClick = { onOpenFullChart(asset.symbol) }) {
                    Icon(Icons.Default.CandlestickChart, contentDescription = "Open advanced chart", tint = ext.gold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetBadgeIcon(symbol = asset.symbol, size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(formatPrice(asset.price), style = MonoPriceLarge)
                            PercentChangePill(changePercent = asset.change24h)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.goldContainer)
                            .border(1.dp, ext.gold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .clickable { onOpenFullChart(asset.symbol) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Pro Chart", style = MaterialTheme.typography.labelSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("15m", "1H", "4H", "1D", "1W").forEach { tf ->
                        val active = timeframe == tf
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                .clickable { timeframe = tf }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(tf, style = MonoTiny, color = if (active) ObsidianBlack else ext.textSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                TradingViewChart(
                    candles = candles,
                    mode = ChartDisplayMode.CANDLE,
                    indicators = ChartIndicatorConfig(showMa = true, showVolume = true),
                    drawingTool = DrawingTool.NONE,
                    height = 220.dp
                )
            }

            item {
                AurexCard {
                    Text("Market Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    val stats = listOf(
                        "24h High" to formatPrice(asset.high24h),
                        "24h Low" to formatPrice(asset.low24h),
                        "24h Volume" to "$${String.format(Locale.US, "%,.1fM", asset.volume24h / 1_000_000.0)}",
                        "Market Cap" to asset.marketCap.ifEmpty { "Institutional" },
                        "Circulating Supply" to asset.circulatingSupply.ifEmpty { "N/A" },
                        "All-Time High" to if (asset.ath > 0) formatPrice(asset.ath) else formatPrice(asset.high24h * 1.15)
                    )
                    stats.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            pair.forEach { (k, v) ->
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(k, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                    Text(v, style = MonoPriceSmall)
                                }
                            }
                        }
                    }
                }
            }

            if (asset.description.isNotEmpty()) {
                item {
                    AurexCard {
                        Text("About ${asset.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(asset.description, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, ext.cardBorder)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MarketActionButton(
                text = "Buy ${asset.symbol}",
                isPositive = true,
                onClick = { onTradeAsset(tradeMode, asset.symbol) },
                modifier = Modifier.weight(1f),
                testTag = "coin_detail_buy"
            )
            MarketActionButton(
                text = "Sell ${asset.symbol}",
                isPositive = false,
                onClick = { onTradeAsset(tradeMode, asset.symbol) },
                modifier = Modifier.weight(1f),
                testTag = "coin_detail_sell"
            )
        }
    }
}
