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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wallet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexTextField
import com.example.ui.components.AurexTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldGradientButton
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    viewModel: AurexViewModel,
    onBack: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf("ALL") }
    var showCreateAlertDialog by remember { mutableStateOf(false) }

    val categories = listOf(
        "ALL" to "All",
        "PRICE_ALERT" to "Price Alerts",
        "ORDER" to "Orders",
        "DEPOSIT" to "Deposits",
        "WITHDRAWAL" to "Withdrawals",
        "SECURITY" to "Security",
        "PROMO" to "Promotions"
    )

    val filtered = remember(notifications, selectedCategory) {
        if (selectedCategory == "ALL") notifications
        else notifications.filter { it.category == selectedCategory }
    }

    val timeFmt = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        AurexTopBar(
            title = "Notifications",
            subtitle = "${notifications.count { !it.isRead }} unread",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { showCreateAlertDialog = true },
                    modifier = Modifier.testTag("notifications_add_alert")
                ) {
                    Icon(Icons.Default.AddAlert, contentDescription = "Create price alert", tint = ext.gold)
                }
                IconButton(
                    onClick = { viewModel.markAllNotificationsRead() },
                    modifier = Modifier.testTag("notifications_mark_all_read")
                ) {
                    Icon(Icons.Default.DoneAll, contentDescription = "Mark all read", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, label) ->
                val active = selectedCategory == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedCategory = key }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.NotificationsNone,
                title = "All Caught Up",
                subtitle = "No notifications in this category yet."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val icon = when (item.category) {
                        "PRICE_ALERT" -> Icons.Default.TrendingUp
                        "ORDER" -> Icons.Default.ReceiptLong
                        "DEPOSIT", "WITHDRAWAL" -> Icons.Default.Wallet
                        "SECURITY" -> Icons.Default.Security
                        else -> Icons.Default.Campaign
                    }
                    AurexCard(
                        useGoldGradient = !item.isRead,
                        onClick = { viewModel.markNotificationRead(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (!item.isRead) ext.goldContainer else ext.elevatedSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = ext.gold, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (!item.isRead) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!item.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(ext.gold)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(item.body, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    timeFmt.format(Date(item.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateAlertDialog) {
        var sym by remember { mutableStateOf("BTC") }
        var target by remember { mutableStateOf("98000") }
        AlertDialog(
            onDismissRequest = { showCreateAlertDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Create Price Alert") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BTC", "ETH", "SOL", "NVDA").forEach { s ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sym == s) ext.gold else ext.elevatedSurface)
                                    .clickable { sym = s }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    s,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sym == s) ObsidianBlack else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    AurexTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = "Target Price (USD)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Set Alert",
                    onClick = {
                        target.toDoubleOrNull()?.let { viewModel.createPriceAlert(sym, it) }
                        showCreateAlertDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateAlertDialog = false }) { Text("Cancel") }
            }
        )
    }
}
