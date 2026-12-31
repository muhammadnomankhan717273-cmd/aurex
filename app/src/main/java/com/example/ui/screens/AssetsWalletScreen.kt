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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.WalletBalanceEntity
import com.example.ui.components.AllocationDonutChart
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexOutlinedButton
import com.example.ui.components.AurexTextField
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AurexGold
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.MarketGreenDark
import com.example.ui.theme.MonoPriceLarge
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun AssetsWalletScreen(
    viewModel: AurexViewModel,
    onOpenDeposit: () -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenP2P: () -> Unit,
    onOpenEarn: () -> Unit,
    onOpenTradeSpot: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val balances by viewModel.balances.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val tick by viewModel.tickCount.collectAsStateWithLifecycle()

    var walletTab by remember { mutableStateOf("OVERVIEW") } // OVERVIEW, SPOT, FUNDING, FUTURES, EARN
    var txFilter by remember { mutableStateOf("ALL") } // ALL, DEPOSIT, WITHDRAWAL, TRANSFER, EARN
    var showTransferDialog by remember { mutableStateOf(false) }
    var inspectedCoin by remember { mutableStateOf<WalletBalanceEntity?>(null) }

    val spotTotal = remember(balances, assets, tick) {
        balances.filter { it.accountType == "SPOT" }.sumOf { (it.available + it.locked) * viewModel.priceForAsset(it.asset) }
    }
    val futuresTotal = remember(balances, assets, tick) {
        balances.filter { it.accountType == "FUTURES" }.sumOf { (it.available + it.locked) * viewModel.priceForAsset(it.asset) }
    }
    val fundingTotal = remember(balances, assets, tick) {
        balances.filter { it.accountType == "FUNDING" }.sumOf { (it.available + it.locked) * viewModel.priceForAsset(it.asset) }
    }
    val earnTotal = remember(balances, assets, tick) {
        balances.filter { it.accountType == "EARN" }.sumOf { (it.available + it.locked) * viewModel.priceForAsset(it.asset) }
    }
    val totalAll = spotTotal + futuresTotal + fundingTotal + earnTotal
    val lockedUsd = remember(balances, assets, tick) {
        balances.sumOf { it.locked * viewModel.priceForAsset(it.asset) }
    }

    val filteredBalances = remember(balances, walletTab) {
        if (walletTab == "OVERVIEW") balances else balances.filter { it.accountType == walletTab }
    }
    val filteredTxs = remember(transactions, txFilter) {
        if (txFilter == "ALL") transactions else transactions.filter { it.type == txFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Multi-Asset Wallet", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        // Balance Summary + Quick Actions
        item {
            AurexCard(useGoldGradient = true) {
                Text("Total Estimated Equity (${prefs.currency})", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (prefs.hideBalances) "••••••••" else formatCurrency(totalAll),
                    style = MonoPriceLarge
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Available", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(if (prefs.hideBalances) "••••" else formatCurrency(totalAll - lockedUsd), style = MonoPriceSmall, color = ext.positive)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("In Orders / Locked", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        Text(if (prefs.hideBalances) "••••" else formatCurrency(lockedUsd), style = MonoPriceSmall, color = ext.gold)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldGradientButton(
                        text = "Deposit",
                        onClick = onOpenDeposit,
                        modifier = Modifier.weight(1f),
                        testTag = "wallet_deposit_button"
                    )
                    AurexOutlinedButton(
                        text = "Withdraw",
                        onClick = onOpenWithdraw,
                        modifier = Modifier.weight(1f),
                        testTag = "wallet_withdraw_button"
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AurexOutlinedButton(
                        text = "Transfer",
                        onClick = { showTransferDialog = true },
                        modifier = Modifier.weight(1f),
                        testTag = "wallet_transfer_button"
                    )
                    AurexOutlinedButton(
                        text = "P2P Desk",
                        onClick = onOpenP2P,
                        modifier = Modifier.weight(1f)
                    )
                    AurexOutlinedButton(
                        text = "Earn",
                        onClick = onOpenEarn,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Asset Allocation Donut Chart Card
        item {
            AurexCard {
                Text("Wallet Allocation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AllocationDonutChart(
                        segments = listOf(
                            AurexGold to spotTotal.toFloat(),
                            InfoBlue to futuresTotal.toFloat(),
                            MarketGreenDark to earnTotal.toFloat(),
                            WarningAmber to fundingTotal.toFloat()
                        ),
                        centerTitle = "4 Wallets",
                        centerSubtitle = "Active",
                        size = 128.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AllocationLegendRow("Spot Wallet", spotTotal, AurexGold)
                        AllocationLegendRow("Futures Wallet", futuresTotal, InfoBlue)
                        AllocationLegendRow("Earn Wallet", earnTotal, MarketGreenDark)
                        AllocationLegendRow("Funding Wallet", fundingTotal, WarningAmber)
                    }
                }
            }
        }

        // Wallet Account Tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("OVERVIEW" to "All", "SPOT" to "Spot", "FUNDING" to "Funding", "FUTURES" to "Futures", "EARN" to "Earn")) { (k, lbl) ->
                    val active = walletTab == k
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                            .clickable { walletTab = k }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelMedium, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Coin Balances
        items(filteredBalances, key = { it.id }) { bal ->
            val usd = (bal.available + bal.locked) * viewModel.priceForAsset(bal.asset)
            AurexCard(
                onClick = { inspectedCoin = bal },
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetBadgeIcon(symbol = bal.asset, size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("${bal.asset} · ${bal.accountType}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Avail ${String.format(Locale.US, "%,.4f", bal.available)}  |  Locked ${String.format(Locale.US, "%,.3f", bal.locked)}",
                                style = MonoTiny,
                                color = ext.textSecondary
                            )
                        }
                    }
                    Text(
                        if (prefs.hideBalances) "••••" else formatCurrency(usd),
                        style = MonoPriceMedium,
                        color = ext.gold
                    )
                }
            }
        }

        // Transaction History Filter Tabs
        item {
            SectionHeader(title = "Transaction History")
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL" to "All", "DEPOSIT" to "Deposits", "WITHDRAWAL" to "Withdrawals", "TRANSFER" to "Transfers", "EARN" to "Earn")) { (k, lbl) ->
                    val active = txFilter == k
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                            .clickable { txFilter = k }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else ext.textSecondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(filteredTxs.take(15), key = { "tx_${it.id}" }) { tx ->
            val statusColor = when (tx.status) {
                "SUCCESS" -> ext.positive
                "FAILED" -> ext.negative
                else -> ext.gold
            }
            AurexCard(contentPadding = PaddingValues(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tx.type} · ${tx.asset} (${tx.network})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(tx.detail, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Text("Tx: ${tx.txHash}", style = MonoTiny, color = ext.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${String.format(Locale.US, "%,.4f", tx.amount)} ${tx.asset}", style = MonoPriceSmall)
                        Text(tx.status, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Internal Wallet Transfer Dialog
    if (showTransferDialog) {
        var assetSym by remember { mutableStateOf("USDT") }
        var fromW by remember { mutableStateOf("SPOT") }
        var toW by remember { mutableStateOf("FUTURES") }
        var amtText by remember { mutableStateOf("1000") }
        AlertDialog(
            onDismissRequest = { showTransferDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Internal Wallet Transfer (0 Fee)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Asset", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("USDT", "BTC", "ETH", "SOL").forEach { sym ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (assetSym == sym) ext.gold else ext.elevatedSurface)
                                    .clickable { assetSym = sym }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(sym, style = MaterialTheme.typography.labelSmall, color = if (assetSym == sym) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("From Wallet", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("SPOT", "FUNDING", "FUTURES", "EARN").forEach { w ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (fromW == w) ext.goldContainer else ext.elevatedSurface)
                                    .border(1.dp, if (fromW == w) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                    .clickable { fromW = w }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(w, style = MaterialTheme.typography.labelSmall, color = if (fromW == w) ext.gold else ext.textSecondary)
                            }
                        }
                    }
                    Text("To Wallet", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("SPOT", "FUNDING", "FUTURES", "EARN").forEach { w ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (toW == w) ext.goldContainer else ext.elevatedSurface)
                                    .border(1.dp, if (toW == w) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                    .clickable { toW = w }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(w, style = MaterialTheme.typography.labelSmall, color = if (toW == w) ext.gold else ext.textSecondary)
                            }
                        }
                    }
                    AurexTextField(
                        value = amtText,
                        onValueChange = { amtText = it },
                        label = "Amount",
                        suffix = assetSym,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Confirm Transfer",
                    onClick = {
                        amtText.toDoubleOrNull()?.let { viewModel.executeInternalTransfer(assetSym, fromW, toW, it) }
                        showTransferDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showTransferDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Coin Details Dialog
    inspectedCoin?.let { bal ->
        val usdVal = (bal.available + bal.locked) * viewModel.priceForAsset(bal.asset)
        AlertDialog(
            onDismissRequest = { inspectedCoin = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssetBadgeIcon(symbol = bal.asset, size = 32.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("${bal.asset} (${bal.accountType} Wallet)")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Available: ${String.format(Locale.US, "%,.4f", bal.available)} ${bal.asset}", style = MonoPriceSmall)
                    Text("Locked: ${String.format(Locale.US, "%,.4f", bal.locked)} ${bal.asset}", style = MonoPriceSmall, color = ext.textSecondary)
                    Text("Est. Value: ${formatCurrency(usdVal)}", style = MonoPriceMedium, color = ext.gold)
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Trade ${bal.asset}",
                    onClick = {
                        inspectedCoin = null
                        onOpenTradeSpot(if (bal.asset == "USDT" || bal.asset == "USDC") "BTC" else bal.asset)
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { inspectedCoin = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AllocationLegendRow(label: String, usdValue: Double, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
        Text(formatCurrency(usdValue), style = MonoTiny, fontWeight = FontWeight.SemiBold)
    }
}
