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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EarnProduct
import com.example.ui.components.AssetBadgeIcon
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexOutlinedButton
import com.example.ui.components.AurexTextField
import com.example.ui.components.AurexTopBar
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceLarge
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.util.Locale

@Composable
fun EarnScreen(
    viewModel: AurexViewModel,
    onBack: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val subscriptions by viewModel.earnSubscriptions.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf("FLEXIBLE") } // FLEXIBLE, FIXED, STAKING, MY_INVESTMENTS
    var subscribingProduct by remember { mutableStateOf<EarnProduct?>(null) }

    val activeSubs = remember(subscriptions) { subscriptions.filter { it.status == "ACTIVE" } }
    val totalStakedUsd = remember(activeSubs, assets) {
        activeSubs.sumOf { it.principal * viewModel.priceForAsset(it.asset) }
    }
    val totalYieldUsd = remember(subscriptions, assets) {
        subscriptions.sumOf { it.accruedYield * viewModel.priceForAsset(it.asset) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AurexTopBar(title = "Aurex Earn", subtitle = "Savings & Institutional Staking", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Yield Summary Card
            item {
                AurexCard(useGoldGradient = true) {
                    Text("Total Active Earn Principal", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                    Spacer(Modifier.height(4.dp))
                    Text(formatCurrency(totalStakedUsd), style = MonoPriceLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Cumulative Yield Earned: +${formatCurrency(totalYieldUsd)}",
                        style = MonoPriceSmall,
                        color = ext.positive,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Product Tabs
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf(
                            "FLEXIBLE" to "Flexible Savings",
                            "FIXED" to "Fixed Savings",
                            "STAKING" to "Staking",
                            "MY_INVESTMENTS" to "My Investments (${activeSubs.size})"
                        )
                    ) { (key, label) ->
                        val active = tab == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                                .clickable { tab = key }
                                .padding(horizontal = 13.dp, vertical = 8.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (tab == "MY_INVESTMENTS") {
                items(subscriptions, key = { it.id }) { sub ->
                    AurexCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AssetBadgeIcon(symbol = sub.asset, size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("${sub.asset} · ${sub.productType}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Principal ${String.format(Locale.US, "%,.4f", sub.principal)} · ${sub.aprPercent}% APR",
                                        style = MonoTiny,
                                        color = ext.textSecondary
                                    )
                                    Text(
                                        "Accrued Yield: +${String.format(Locale.US, "%.4f", sub.accruedYield)} ${sub.asset}",
                                        style = MonoTiny,
                                        color = ext.positive
                                    )
                                }
                            }
                            if (sub.status == "ACTIVE") {
                                AurexOutlinedButton(
                                    text = "Redeem",
                                    onClick = { viewModel.redeemEarn(sub) }
                                )
                            } else {
                                Text("REDEEMED", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            }
                        }
                    }
                }
            } else {
                val products = viewModel.earnProducts.filter { it.type == tab }
                items(products, key = { it.id }) { prod ->
                    AurexCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                AssetBadgeIcon(symbol = prod.asset, size = 38.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${prod.tag} · Min ${prod.minAmount} ${prod.asset}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${String.format(Locale.US, "%.2f", prod.aprPercent)}% APR", style = MonoPriceMedium, color = ext.positive, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                GoldGradientButton(
                                    text = "Subscribe",
                                    onClick = { subscribingProduct = prod }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    subscribingProduct?.let { prod ->
        var amt by remember { mutableStateOf(if (prod.asset == "USDT" || prod.asset == "USDC") "500" else prod.minAmount.toString()) }
        val amtVal = amt.toDoubleOrNull() ?: 0.0
        val estAnnual = amtVal * (prod.aprPercent / 100.0)
        AlertDialog(
            onDismissRequest = { subscribingProduct = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Subscribe · ${prod.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("APR: ${prod.aprPercent}% · Term: ${if (prod.durationDays == 0) "Flexible" else "${prod.durationDays} Days"}", style = MonoPriceSmall, color = ext.positive)
                    AurexTextField(
                        value = amt,
                        onValueChange = { amt = it },
                        label = "Subscription Amount",
                        suffix = prod.asset,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text(
                        "Est. Annual Yield: +${String.format(Locale.US, "%.4f", estAnnual)} ${prod.asset}",
                        style = MonoTiny,
                        color = ext.gold
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Confirm Subscribe",
                    onClick = {
                        viewModel.subscribeEarn(prod, amtVal)
                        subscribingProduct = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { subscribingProduct = null }) { Text("Cancel") } }
        )
    }
}
