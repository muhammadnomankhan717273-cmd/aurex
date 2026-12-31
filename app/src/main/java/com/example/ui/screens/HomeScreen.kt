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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AssetCategory
import com.example.data.MarketAsset
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexOutlinedButton
import com.example.ui.components.ChartDisplayMode
import com.example.ui.components.ChartIndicatorConfig
import com.example.ui.components.DemoEnvironmentBanner
import com.example.ui.components.DrawingTool
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.MiniSparkline
import com.example.ui.components.PercentChangePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.TradingViewChart
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPercent
import com.example.ui.components.formatPrice
import com.example.ui.theme.AurexGold
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceLarge
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: AurexViewModel,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDeposit: () -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenP2P: () -> Unit,
    onOpenEarn: () -> Unit,
    onOpenMarkets: () -> Unit,
    onOpenAssets: () -> Unit,
    onOpenTrade: (mode: String, symbol: String) -> Unit,
    onOpenCoinDetail: (symbol: String) -> Unit,
    onOpenFullChart: (symbol: String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val balances by viewModel.balances.collectAsStateWithLifecycle()
    val positions by viewModel.positions.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val tick by viewModel.tickCount.collectAsStateWithLifecycle()

    val totalBalance = remember(balances, positions, assets, tick) { viewModel.computeTotalPortfolioUsd() }
    val pnl24h = remember(totalBalance, tick) { totalBalance * 0.0242 }
    var overviewSymbol by remember { mutableStateOf("BTC") }
    var moversTab by remember { mutableIntStateOf(0) } // 0 Trending, 1 Gainers, 2 Losers

    val cryptoAssets = remember(assets) { assets.filter { it.category == AssetCategory.CRYPTO && it.symbol != "USDT" && it.symbol != "USDC" } }
    val watchlist = remember(assets, favorites) { assets.filter { favorites.contains(it.symbol) }.take(6) }
    val moversList = remember(cryptoAssets, moversTab) {
        when (moversTab) {
            0 -> cryptoAssets.filter { it.isTrending }.ifEmpty { cryptoAssets.take(5) }
            1 -> cryptoAssets.sortedByDescending { it.change24h }.take(5)
            else -> cryptoAssets.sortedBy { it.change24h }.take(5)
        }
    }

    val overviewAsset = remember(assets, overviewSymbol) { viewModel.getAssetBySymbol(overviewSymbol) }
    val overviewCandles = remember(overviewSymbol, overviewAsset.price) {
        viewModel.marketEngine.generateCandles(overviewSymbol, overviewAsset.price, "1H", 28)
    }

    val avatarPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_profile_avatar_1798642067330) else null
    val promoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_promo_1798642067336) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Environment Mode Indicator
        item {
            DemoEnvironmentBanner(
                isDemoMode = prefs.isDemoMode,
                onToggleMode = { viewModel.setDemoMode(!prefs.isDemoMode) }
            )
        }

        // 2. Top Header: Avatar, Greeting, Quick Theme Toggle & Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenProfile)
                        .testTag("home_profile_header")
                ) {
                    AsyncImage(
                        model = R.drawable.img_profile_avatar_1798642067330,
                        contentDescription = "Profile avatar",
                        placeholder = avatarPreview,
                        error = avatarPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ext.gold, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Welcome back,",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                        Text(
                            text = prefs.userName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            viewModel.setThemeMode(if (ext.isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                        },
                        modifier = Modifier.testTag("home_theme_quick_toggle")
                    ) {
                        Icon(
                            imageVector = if (ext.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Light or Dark theme",
                            tint = ext.gold
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = ext.gold, contentColor = ObsidianBlack) {
                                        Text("$unreadCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // 3. Portfolio Hero Balance Card
        item {
            AurexCard(
                useGoldGradient = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Total Portfolio Balance (${prefs.currency})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.textSecondary
                        )
                        IconButton(
                            onClick = { viewModel.toggleHideBalances() },
                            modifier = Modifier.testTag("home_toggle_balance_visibility")
                        ) {
                            Icon(
                                imageVector = if (prefs.hideBalances) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle balance privacy",
                                tint = ext.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ext.positiveContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "24h +2.42%",
                            style = MonoTiny,
                            color = ext.positive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = if (prefs.hideBalances) "••••••••" else formatCurrency(totalBalance),
                    style = MonoPriceLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (prefs.hideBalances) "24h PnL: ••••" else "24h PnL: +${formatCurrency(pnl24h)} · All Wallets",
                    style = MonoPriceSmall,
                    color = ext.positive
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoldGradientButton(
                        text = "Deposit",
                        onClick = onOpenDeposit,
                        modifier = Modifier.weight(1f),
                        testTag = "home_deposit_button"
                    )
                    AurexOutlinedButton(
                        text = "Withdraw",
                        onClick = onOpenWithdraw,
                        modifier = Modifier.weight(1f),
                        testTag = "home_withdraw_button"
                    )
                }
            }
        }

        // 4. Quick Multi-Asset Trading & Utility Shortcuts
        item {
            val shortcuts = listOf(
                Triple("Spot Buy", Icons.Default.SwapHoriz) { onOpenTrade("SPOT", "BTC") },
                Triple("Futures", Icons.Default.CandlestickChart) { onOpenTrade("FUTURES", "BTCUSDT") },
                Triple("Stocks", Icons.Default.AccountBalance) { onOpenTrade("STOCKS", "NVDA") },
                Triple("Forex", Icons.Default.CurrencyExchange) { onOpenTrade("FOREX", "EUR/USD") },
                Triple("Binary", Icons.Default.Bolt) { onOpenTrade("BINARY", "BTC") },
                Triple("P2P Desk", Icons.Default.People) { onOpenP2P() },
                Triple("Earn APR", Icons.Default.Savings) { onOpenEarn() },
                Triple("Charts", Icons.AutoMirrored.Filled.ShowChart) { onOpenFullChart("BTC") }
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shortcuts.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (label, icon, action) ->
                            QuickShortcutTile(
                                label = label,
                                icon = icon,
                                onClick = action,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 5. Watchlist Preview Strip
        item {
            SectionHeader(title = "Watchlist", actionLabel = "All Markets", onActionClick = onOpenMarkets)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(watchlist, key = { it.symbol }) { asset ->
                    AurexCard(
                        onClick = { onOpenCoinDetail(asset.symbol) },
                        modifier = Modifier.width(156.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AssetBadgeIcon(symbol = asset.symbol, size = 28.dp)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(asset.symbol, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(asset.category.label, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        MiniSparkline(
                            points = asset.sparkline,
                            isPositive = asset.change24h >= 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(formatPrice(asset.price), style = MonoPriceMedium)
                        Text(
                            formatPercent(asset.change24h),
                            style = MonoTiny,
                            color = if (asset.change24h >= 0) ext.positive else ext.negative
                        )
                    }
                }
            }
        }

        // 6. Live Market Overview Chart Card
        item {
            AurexCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Market Pulse · ${overviewAsset.pair}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${formatPrice(overviewAsset.price)}  (${formatPercent(overviewAsset.change24h)})",
                            style = MonoPriceSmall,
                            color = if (overviewAsset.change24h >= 0) ext.positive else ext.negative
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BTC", "ETH", "SOL").forEach { sym ->
                            val active = overviewSymbol == sym
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ext.gold else ext.elevatedSurface)
                                    .clickable { overviewSymbol = sym }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    sym,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                TradingViewChart(
                    candles = overviewCandles,
                    mode = ChartDisplayMode.AREA,
                    indicators = ChartIndicatorConfig(showMa = false, showVolume = false, showGrid = true),
                    drawingTool = DrawingTool.NONE,
                    height = 148.dp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AurexOutlinedButton(
                        text = "Full Chart",
                        onClick = { onOpenFullChart(overviewSymbol) },
                        modifier = Modifier.weight(1f)
                    )
                    GoldGradientButton(
                        text = "Trade $overviewSymbol",
                        onClick = { onOpenTrade("SPOT", overviewSymbol) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 7. Promotional Institutional Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(MaterialTheme.shapes.large)
                    .border(1.dp, ext.gold.copy(alpha = 0.35f), MaterialTheme.shapes.large)
                    .clickable(onClick = onOpenEarn)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_promo_1798642067336,
                    contentDescription = "Aurex Yield Promotional Banner",
                    placeholder = promoPreview,
                    error = promoPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.88f), ObsidianBlack.copy(alpha = 0.35f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AurexGold)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("AUREX EARN · FEATURED", style = MaterialTheme.typography.labelSmall, color = ObsidianBlack, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(
                            "Up to 11.80% APR on USDT Vaults",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Flexible redemptions · Zero lockup on core stablecoins →",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        // 8. Tabbed Markets: Trending / Top Gainers / Top Losers
        item {
            Column {
                SectionHeader(title = "Markets Overview", actionLabel = "Explore All", onActionClick = onOpenMarkets)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Trending", "Top Gainers", "Top Losers").forEachIndexed { idx, label ->
                        val active = moversTab == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                                .clickable { moversTab = idx }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        items(moversList, key = { "mover_${moversTab}_${it.symbol}" }) { asset ->
            MarketMoverRow(
                asset = asset,
                onClick = { onOpenCoinDetail(asset.symbol) }
            )
        }

        // 9. Recent Transactions Preview
        item {
            SectionHeader(title = "Recent Activity", actionLabel = "Wallet History", onActionClick = onOpenAssets)
            Spacer(Modifier.height(8.dp))
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                val recent = transactions.take(4)
                if (recent.isEmpty()) {
                    Text("No recent wallet activity.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                } else {
                    recent.forEachIndexed { index, tx ->
                        val isIn = tx.type == "DEPOSIT" || tx.type == "EARN"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isIn) ext.positiveContainer else ext.goldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        tint = if (isIn) ext.positive else ext.gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("${tx.type} · ${tx.asset}", style = MaterialTheme.typography.titleSmall)
                                    Text(tx.detail, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (isIn) "+" else "-"}${String.format(Locale.US, "%,.3f", tx.amount)} ${tx.asset}",
                                    style = MonoPriceSmall,
                                    color = if (isIn) ext.positive else MaterialTheme.colorScheme.onSurface
                                )
                                Text(tx.status, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            }
                        }
                        if (index < recent.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(ext.cardBorder.copy(alpha = 0.6f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(ext.goldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = ext.gold, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MarketMoverRow(
    asset: MarketAsset,
    onClick: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    AurexCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.2f)) {
                AssetBadgeIcon(symbol = asset.symbol, size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(asset.pair, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(asset.name, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            MiniSparkline(
                points = asset.sparkline,
                isPositive = asset.change24h >= 0,
                modifier = Modifier
                    .width(58.dp)
                    .height(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatPrice(asset.price), style = MonoPriceMedium)
                Spacer(Modifier.height(3.dp))
                PercentChangePill(changePercent = asset.change24h)
            }
        }
    }
}
