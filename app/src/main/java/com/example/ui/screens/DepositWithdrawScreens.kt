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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexOutlinedButton
import com.example.ui.components.AurexQrCodeBox
import com.example.ui.components.AurexTextField
import com.example.ui.components.AurexTopBar
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun DepositScreen(
    viewModel: AurexViewModel,
    onBack: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val clipboard = LocalClipboardManager.current
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val coins = listOf("USDT", "BTC", "ETH", "SOL", "BNB", "USDC")
    var selectedCoin by remember { mutableStateOf("USDT") }
    val networksForCoin = remember(selectedCoin) {
        when (selectedCoin) {
            "BTC" -> listOf("BTC" to "bc1q9x8k2m4p7n6v0r5t3w8z4q1y9c2k7m2p", "BEP20" to "0x91A4F8B20C3E447D9B2A8F12E3D4C5B6A7F89012")
            "ETH" -> listOf("ERC20" to "0x71C7656EC7ab88b098defB751B7401B5f6d8976F", "Arbitrum" to "0x71C7656EC7ab88b098defB751B7401B5f6d8976F")
            "SOL" -> listOf("SOL" to "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU")
            else -> listOf(
                "TRC20" to "TX8p9K4rQ2vM7zL6nB3wS5jC1fH9dE2uA4",
                "ERC20" to "0x71C7656EC7ab88b098defB751B7401B5f6d8976F",
                "BEP20" to "0x91A4F8B20C3E447D9B2A8F12E3D4C5B6A7F89012",
                "SOL" to "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU"
            )
        }
    }
    var selectedNetIdx by remember(selectedCoin) { mutableStateOf(0) }
    val (networkName, depositAddress) = networksForCoin.getOrElse(selectedNetIdx) { networksForCoin.first() }
    var copied by remember(depositAddress) { mutableStateOf(false) }
    var simAmount by remember(selectedCoin) {
        mutableStateOf(if (selectedCoin == "USDT" || selectedCoin == "USDC") "2500" else "0.25")
    }
    val depositHistory = remember(transactions) { transactions.filter { it.type == "DEPOSIT" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AurexTopBar(title = "Deposit Crypto", subtitle = "Instant multi-chain credit", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Select Cryptocurrency
            item {
                Text("1. Select Cryptocurrency", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(coins) { coin ->
                        val active = selectedCoin == coin
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedCoin = coin }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssetBadgeIcon(symbol = coin, size = 22.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(coin, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Select Network
            item {
                Text("2. Select Network", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    networksForCoin.forEachIndexed { idx, (net, _) ->
                        val active = selectedNetIdx == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(9.dp))
                                .clickable { selectedNetIdx = idx }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(net, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // QR Code + Deposit Address + Copy
            item {
                AurexCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AurexQrCodeBox(payload = "$selectedCoin:$networkName:$depositAddress", size = 180.dp)
                        Spacer(Modifier.height(14.dp))
                        Text("$selectedCoin Deposit Address ($networkName)", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ext.elevatedSurface)
                                .clickable {
                                    clipboard.setText(AnnotatedString(depositAddress))
                                    copied = true
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = depositAddress,
                                style = MonoTiny,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (copied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                                contentDescription = "Copy deposit address",
                                tint = if (copied) ext.positive else ext.gold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Minimum Deposit", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(if (selectedCoin == "BTC") "0.0001 BTC" else "10.00 $selectedCoin", style = MonoTiny)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Expected Arrival", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text("1 Network Confirmation (~2m)", style = MonoTiny, color = ext.positive)
                        }
                    }
                }
            }

            // Network Warning Callout
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.goldContainer)
                        .border(1.dp, ext.gold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = ext.gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Send only $selectedCoin over the $networkName network to this address. Sending assets on an unsupported chain may result in permanent loss.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Interactive Demo Deposit Simulator
            item {
                AurexCard {
                    Text("Simulate Incoming Deposit (Demo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    AurexTextField(
                        value = simAmount,
                        onValueChange = { simAmount = it },
                        label = "Deposit Amount",
                        suffix = selectedCoin,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldGradientButton(
                            text = "Confirm Deposit",
                            onClick = {
                                simAmount.toDoubleOrNull()?.let { viewModel.simulateDeposit(selectedCoin, networkName, it, false) }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "deposit_simulate_success"
                        )
                        AurexOutlinedButton(
                            text = "Test Failure",
                            onClick = {
                                simAmount.toDoubleOrNull()?.let { viewModel.simulateDeposit(selectedCoin, networkName, it, true) }
                            },
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                }
            }

            item { SectionHeader(title = "Deposit History (${depositHistory.size})") }
            items(depositHistory, key = { "dep_${it.id}" }) { tx ->
                val color = when (tx.status) {
                    "SUCCESS" -> ext.positive
                    "FAILED" -> ext.negative
                    else -> ext.gold
                }
                AurexCard(contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${String.format(Locale.US, "%,.4f", tx.amount)} ${tx.asset} · ${tx.network}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Tx: ${tx.txHash}", style = MonoTiny, color = ext.textMuted)
                        }
                        Text(tx.status, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WithdrawalScreen(
    viewModel: AurexViewModel,
    onBack: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val balances by viewModel.balances.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val savedAddresses by viewModel.savedAddresses.collectAsStateWithLifecycle()

    val coins = listOf("USDT", "BTC", "ETH", "SOL", "BNB")
    var selectedCoin by remember { mutableStateOf("USDT") }
    var selectedNetwork by remember(selectedCoin) {
        mutableStateOf(
            when (selectedCoin) {
                "BTC" -> "BTC"
                "ETH" -> "ERC20"
                "SOL" -> "SOL"
                else -> "TRC20"
            }
        )
    }
    var address by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var showAddressBook by remember { mutableStateOf(false) }
    var showOtpModal by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("604912") }

    val available = remember(balances, selectedCoin) {
        balances.firstOrNull { it.id == "SPOT_$selectedCoin" }?.available ?: 0.0
    }
    val fee = when (selectedCoin) {
        "BTC" -> 0.0002
        "ETH" -> 0.0025
        "SOL" -> 0.01
        "BNB" -> 0.001
        else -> 1.0
    }
    val amountVal = amountText.toDoubleOrNull() ?: 0.0
    val receiveVal = (amountVal - fee).coerceAtLeast(0.0)
    val withdrawHistory = remember(transactions) { transactions.filter { it.type == "WITHDRAWAL" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AurexTopBar(title = "Withdraw Crypto", subtitle = "2FA & OTP protected", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Select Asset", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(coins) { coin ->
                        val active = selectedCoin == coin
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedCoin = coin }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssetBadgeIcon(symbol = coin, size = 22.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(coin, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                AurexCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Destination Address ($selectedNetwork)", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                        TextButton(onClick = { showAddressBook = true }) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = ext.gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Address Book", color = ext.gold)
                        }
                    }
                    AurexTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = "Recipient Wallet Address",
                        placeholder = "Paste or pick from Address Book",
                        testTag = "withdraw_address_input"
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Available: ${String.format(Locale.US, "%,.4f", available)} $selectedCoin", style = MonoTiny, color = ext.textSecondary)
                        TextButton(onClick = { amountText = String.format(Locale.US, "%.4f", available) }) {
                            Text("MAX", color = ext.gold, fontWeight = FontWeight.Bold)
                        }
                    }
                    AurexTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = "Withdrawal Amount",
                        suffix = selectedCoin,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        testTag = "withdraw_amount_input"
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Network Fee", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        Text("$fee $selectedCoin", style = MonoTiny)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("You Will Receive", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${String.format(Locale.US, "%,.4f", receiveVal)} $selectedCoin", style = MonoPriceSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(14.dp))
                    GoldGradientButton(
                        text = "Proceed to Security Verification",
                        onClick = { showOtpModal = true },
                        enabled = address.length >= 8 && amountVal > fee,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "withdraw_submit_button"
                    )
                }
            }

            item { SectionHeader(title = "Withdrawal History (${withdrawHistory.size})") }
            items(withdrawHistory, key = { "wdr_${it.id}" }) { tx ->
                AurexCard(contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${String.format(Locale.US, "%,.4f", tx.amount)} ${tx.asset} (${tx.network})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("To: ${tx.detail} · Fee ${tx.fee}", style = MonoTiny, color = ext.textSecondary)
                        }
                        Text(tx.status, style = MaterialTheme.typography.labelSmall, color = ext.positive, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAddressBook) {
        AlertDialog(
            onDismissRequest = { showAddressBook = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Saved Address Book") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedAddresses.forEach { saved ->
                        AurexCard(
                            onClick = {
                                selectedCoin = saved.asset
                                selectedNetwork = saved.network
                                address = saved.address
                                showAddressBook = false
                            },
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Text("${saved.label} (${saved.asset} · ${saved.network})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(saved.address, style = MonoTiny, color = ext.textSecondary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddressBook = false }) { Text("Close") }
            }
        )
    }

    if (showOtpModal) {
        AlertDialog(
            onDismissRequest = { showOtpModal = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Security OTP Confirmation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Confirm withdrawal of ${String.format(Locale.US, "%,.4f", receiveVal)} $selectedCoin to ${address.take(10)}... via 2FA/SMS OTP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                    AurexTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 6) otpInput = it },
                        label = "6-Digit Security Code",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Confirm Withdrawal",
                    onClick = {
                        showOtpModal = false
                        viewModel.executeWithdrawal(selectedCoin, selectedNetwork, address, amountVal, fee)
                        amountText = ""
                    },
                    enabled = otpInput.length == 6
                )
            },
            dismissButton = {
                TextButton(onClick = { showOtpModal = false }) { Text("Cancel") }
            }
        )
    }
}
