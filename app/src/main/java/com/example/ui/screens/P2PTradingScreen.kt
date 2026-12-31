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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.P2PMerchantOffer
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexOutlinedButton
import com.example.ui.components.AurexTextField
import com.example.ui.components.AurexTopBar
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.MarketActionButton
import com.example.ui.components.SectionHeader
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
fun P2PTradingScreen(
    viewModel: AurexViewModel,
    onBack: () -> Unit,
    onOpenOrderDetail: (Long) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val offers by viewModel.p2pOffers.collectAsStateWithLifecycle()
    val p2pOrders by viewModel.p2pOrders.collectAsStateWithLifecycle()

    var isBuyTab by remember { mutableStateOf(true) }
    var selectedAsset by remember { mutableStateOf("USDT") }
    var selectedFiat by remember { mutableStateOf("USD") }
    var paymentFilter by remember { mutableStateOf("All") }
    var showOrdersView by remember { mutableStateOf(false) }
    var showCreateAd by remember { mutableStateOf(false) }
    var activeTradeOffer by remember { mutableStateOf<P2PMerchantOffer?>(null) }
    var inspectedMerchant by remember { mutableStateOf<P2PMerchantOffer?>(null) }

    val filteredOffers = remember(offers, isBuyTab, selectedAsset, paymentFilter) {
        offers.filter {
            it.isUserBuying == isBuyTab &&
                it.asset == selectedAsset &&
                (paymentFilter == "All" || it.paymentMethods.contains(paymentFilter))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AurexTopBar(
            title = "P2P Marketplace",
            subtitle = "Zero-fee escrow · Verified merchants",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { showCreateAd = true },
                    modifier = Modifier.testTag("p2p_create_ad_button")
                ) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Create P2P Ad", tint = ext.gold)
                }
                IconButton(onClick = { showOrdersView = !showOrdersView }) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = "P2P Orders History", tint = if (showOrdersView) ext.gold else MaterialTheme.colorScheme.onBackground)
                }
            }
        )

        if (showOrdersView) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader(
                        title = "P2P Order History (${p2pOrders.size})",
                        actionLabel = "Back to Market",
                        onActionClick = { showOrdersView = false }
                    )
                }
                items(p2pOrders, key = { it.id }) { ord ->
                    AurexCard(onClick = { onOpenOrderDetail(ord.id) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(
                                    "${if (ord.isBuy) "BUY" else "SELL"} ${ord.asset} · ${ord.merchantName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${formatCurrency(ord.fiatAmount)} → ${String.format(Locale.US, "%.4f", ord.cryptoAmount)} ${ord.asset}",
                                    style = MonoTiny,
                                    color = ext.textSecondary
                                )
                            }
                            Text(
                                ord.status.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ord.status == "RELEASED") ext.positive else ext.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Buy / Sell Segmented Bar + Fiat Picker
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ext.elevatedSurface)
                                .padding(3.dp)
                        ) {
                            listOf(true to "Buy Crypto", false to "Sell Crypto").forEach { (buy, lbl) ->
                                val active = isBuyTab == buy
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) ext.gold else Color.Transparent)
                                        .clickable { isBuyTab = buy }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(lbl, style = MaterialTheme.typography.labelMedium, color = if (active) ObsidianBlack else ext.textSecondary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("USD", "EUR", "GBP").forEach { f ->
                                val active = selectedFiat == f
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                        .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(7.dp))
                                        .clickable { selectedFiat = f }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(f, style = MonoTiny, color = if (active) ext.gold else ext.textSecondary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Asset & Payment Method Filters
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("USDT", "BTC", "ETH")) { sym ->
                            val active = selectedAsset == sym
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                                    .clickable { selectedAsset = sym }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(sym, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("All", "Bank Transfer", "Wise", "Zelle", "SEPA", "Local Pay")) { pm ->
                            val active = paymentFilter == pm
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(8.dp))
                                    .clickable { paymentFilter = pm }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(pm, style = MaterialTheme.typography.labelSmall, color = if (active) ext.gold else ext.textSecondary)
                            }
                        }
                    }
                }

                // Merchant Offers
                items(filteredOffers, key = { it.id }) { offer ->
                    AurexCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { inspectedMerchant = offer }
                            ) {
                                Text(offer.merchantName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (offer.isVerified) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.Verified, contentDescription = "Verified merchant", tint = ext.gold, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("${offer.completedOrders} orders · ${offer.completionRate}%", style = MonoTiny, color = ext.textSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text("${formatPrice(offer.price)} $selectedFiat", style = MonoPriceMedium, color = ext.gold)
                                Text(
                                    "Limits: ${formatCurrency(offer.minLimit)} – ${formatCurrency(offer.maxLimit)}",
                                    style = MonoTiny,
                                    color = ext.textSecondary
                                )
                                Text(
                                    "Available: ${String.format(Locale.US, "%,.2f", offer.availableCrypto)} ${offer.asset}",
                                    style = MonoTiny,
                                    color = ext.textMuted
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    offer.paymentMethods.forEach { method ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(ext.elevatedSurface)
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text(method, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                                        }
                                    }
                                }
                            }
                            MarketActionButton(
                                text = if (isBuyTab) "Buy" else "Sell",
                                isPositive = isBuyTab,
                                onClick = { activeTradeOffer = offer }
                            )
                        }
                    }
                }
            }
        }
    }

    // Place P2P Order Dialog
    activeTradeOffer?.let { offer ->
        var fiatInput by remember { mutableStateOf("500") }
        var chosenMethod by remember { mutableStateOf(offer.paymentMethods.first()) }
        val fiatAmt = fiatInput.toDoubleOrNull() ?: 0.0
        val cryptoOut = fiatAmt / offer.price
        AlertDialog(
            onDismissRequest = { activeTradeOffer = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("${if (offer.isUserBuying) "Buy" else "Sell"} ${offer.asset} · ${offer.merchantName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Unit Price: ${formatPrice(offer.price)} ${offer.fiat}", style = MonoPriceSmall, color = ext.gold)
                    AurexTextField(
                        value = fiatInput,
                        onValueChange = { fiatInput = it },
                        label = "Amount (${offer.fiat})",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text("Receive: ${String.format(Locale.US, "%.4f", cryptoOut)} ${offer.asset}", style = MonoPriceSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        offer.paymentMethods.forEach { m ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (chosenMethod == m) ext.gold else ext.elevatedSurface)
                                    .clickable { chosenMethod = m }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(m, style = MaterialTheme.typography.labelSmall, color = if (chosenMethod == m) ObsidianBlack else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Open Escrow Order",
                    onClick = {
                        if (fiatAmt > 0) {
                            activeTradeOffer = null
                            viewModel.createP2POrder(offer, fiatAmt, chosenMethod) { orderId ->
                                onOpenOrderDetail(orderId)
                            }
                        }
                    }
                )
            },
            dismissButton = { TextButton(onClick = { activeTradeOffer = null }) { Text("Cancel") } }
        )
    }

    // Merchant Profile Dialog
    inspectedMerchant?.let { m ->
        AlertDialog(
            onDismissRequest = { inspectedMerchant = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(m.merchantName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status: Verified Institutional Merchant", color = ext.gold, style = MaterialTheme.typography.labelMedium)
                    Text("30d Completion Rate: ${m.completionRate}%", style = MonoPriceSmall)
                    Text("Completed Trades: ${m.completedOrders}", style = MonoPriceSmall)
                    Text("Avg. Release Time: 2 min 14 sec", style = MonoPriceSmall)
                    Text("Supported Payments: ${m.paymentMethods.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                }
            },
            confirmButton = { TextButton(onClick = { inspectedMerchant = null }) { Text("Close", color = ext.gold) } }
        )
    }

    // Create Advertisement Dialog
    if (showCreateAd) {
        var adPrice by remember { mutableStateOf("1.002") }
        var adMin by remember { mutableStateOf("100") }
        var adMax by remember { mutableStateOf("5000") }
        AlertDialog(
            onDismissRequest = { showCreateAd = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Create P2P Advertisement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Post a ${if (isBuyTab) "Buy" else "Sell"} $selectedAsset / $selectedFiat offer.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    AurexTextField(value = adPrice, onValueChange = { adPrice = it }, label = "Fixed Price ($selectedFiat)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    AurexTextField(value = adMin, onValueChange = { adMin = it }, label = "Min Limit", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    AurexTextField(value = adMax, onValueChange = { adMax = it }, label = "Max Limit", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Publish Ad",
                    onClick = {
                        viewModel.publishP2PAd(
                            asset = selectedAsset,
                            fiat = selectedFiat,
                            isBuy = isBuyTab,
                            price = adPrice.toDoubleOrNull() ?: 1.0,
                            minLimit = adMin.toDoubleOrNull() ?: 50.0,
                            maxLimit = adMax.toDoubleOrNull() ?: 5000.0,
                            methods = listOf("Bank Transfer", "Wise")
                        )
                        showCreateAd = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showCreateAd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun P2POrderDetailScreen(
    orderId: Long,
    viewModel: AurexViewModel,
    onBack: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val orders by viewModel.p2pOrders.collectAsStateWithLifecycle()
    val order = remember(orders, orderId) { orders.firstOrNull { it.id == orderId } ?: orders.firstOrNull() }
    val chatMessages by viewModel.observeP2PChat(orderId).collectAsStateWithLifecycle(initialValue = emptyList())
    var chatDraft by remember { mutableStateOf("") }
    var showDisputeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AurexTopBar(
            title = "P2P Order #$orderId",
            subtitle = order?.status?.replace("_", " ") ?: "Escrow",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showDisputeDialog = true }) {
                    Icon(Icons.Default.Gavel, contentDescription = "Open dispute center", tint = ext.negative)
                }
            }
        )

        if (order != null) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Order Summary & Payment Instructions
                item {
                    AurexCard(useGoldGradient = true) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${if (order.isBuy) "Buying" else "Selling"} ${order.asset}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(order.status.replace("_", " "), style = MaterialTheme.typography.labelMedium, color = ext.gold, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Merchant: ${order.merchantName}", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Text("Fiat Amount: ${formatCurrency(order.fiatAmount)} (${order.fiat})", style = MonoPriceSmall)
                        Text("Crypto Amount: ${String.format(Locale.US, "%.4f", order.cryptoAmount)} ${order.asset}", style = MonoPriceSmall, color = ext.gold)
                        Text("Payment Method: ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ext.elevatedSurface)
                                .padding(10.dp)
                        ) {
                            Column {
                                Text("Payment Instructions", style = MaterialTheme.typography.labelSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                                Text("Account Holder: ${order.merchantName} LLC", style = MaterialTheme.typography.bodySmall)
                                Text("IBAN / Routing: AX88-0019-4821-7720", style = MonoTiny, color = ext.textSecondary)
                                Text("Memo Reference: #AX-P2P-${order.id}", style = MonoTiny, color = ext.textSecondary)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (order.status == "AWAITING_PAYMENT") {
                                GoldGradientButton(
                                    text = "Mark as Paid",
                                    onClick = { viewModel.updateP2POrderStatus(order, "PAID") },
                                    modifier = Modifier.weight(1f),
                                    testTag = "p2p_mark_paid"
                                )
                            }
                            if (order.status == "PAID") {
                                MarketActionButton(
                                    text = "Release Crypto",
                                    isPositive = true,
                                    onClick = { viewModel.updateP2POrderStatus(order, "RELEASED") },
                                    modifier = Modifier.weight(1f),
                                    testTag = "p2p_release_crypto"
                                )
                            }
                            if (order.status != "RELEASED" && order.status != "DISPUTED") {
                                AurexOutlinedButton(
                                    text = "Dispute",
                                    onClick = { showDisputeDialog = true },
                                    modifier = Modifier.weight(0.75f)
                                )
                            }
                        }
                    }
                }

                // Live Escrow Chat
                item {
                    Text("Escrow Chat with ${order.merchantName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(chatMessages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (msg.isMe) ext.goldContainer else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (msg.isMe) ext.gold.copy(alpha = 0.4f) else ext.cardBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(msg.content, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Chat Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, ext.cardBorder)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AurexTextField(
                    value = chatDraft,
                    onValueChange = { chatDraft = it },
                    label = "Message counterparty...",
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        viewModel.sendP2PMessage(order.id, order.merchantName, chatDraft)
                        chatDraft = ""
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send chat message", tint = ext.gold)
                }
            }
        }
    }

    if (showDisputeDialog && order != null) {
        var reason by remember { mutableStateOf("Payment sent but counterparty delayed release.") }
        AlertDialog(
            onDismissRequest = { showDisputeDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("P2P Dispute Center") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aurex Escrow Arbitration will freeze funds and review payment proof.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    AurexTextField(value = reason, onValueChange = { reason = it }, label = "Dispute Reason", singleLine = false)
                }
            },
            confirmButton = {
                MarketActionButton(
                    text = "Submit Dispute",
                    isPositive = false,
                    onClick = {
                        viewModel.updateP2POrderStatus(order, "DISPUTED")
                        showDisputeDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showDisputeDialog = false }) { Text("Cancel") } }
        )
    }
}
