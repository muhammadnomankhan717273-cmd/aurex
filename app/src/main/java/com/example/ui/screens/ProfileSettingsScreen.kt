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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexTextField
import com.example.ui.components.GoldGradientButton
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.AurexViewModel

private enum class ProfileModal {
    NONE,
    PERSONAL_INFO,
    KYC_DETAILS,
    SECURITY_CENTER,
    DEVICES_SESSIONS,
    NOTIF_SETTINGS,
    LANGUAGE,
    CURRENCY,
    HELP_FAQ,
    LIVE_CHAT,
    TERMS,
    PRIVACY,
    RISK,
    ABOUT
}

@Composable
fun ProfileSettingsScreen(
    viewModel: AurexViewModel,
    onOpenAuthStep: (AuthStep) -> Unit,
    onLogout: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val sessions by viewModel.deviceSessions.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportChatMessages.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var activeModal by remember { mutableStateOf(ProfileModal.NONE) }
    var copiedId by remember { mutableStateOf(false) }
    val avatarPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_profile_avatar_1798642067330) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Profile & Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        // Profile Overview Card
        item {
            AurexCard(useGoldGradient = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = R.drawable.img_profile_avatar_1798642067330,
                        contentDescription = "Profile photo",
                        placeholder = avatarPreview,
                        error = avatarPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .border(2.dp, ext.gold, CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prefs.userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(prefs.userEmail, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Text(prefs.userPhone, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ext.elevatedSurface)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(prefs.accountId))
                                        copiedId = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("ID: ${prefs.accountId}", style = MonoTiny)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Account ID", tint = ext.gold, modifier = Modifier.size(12.dp))
                                if (copiedId) {
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copied", style = MaterialTheme.typography.labelSmall, color = ext.positive)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ext.positiveContainer)
                                    .clickable { activeModal = ProfileModal.KYC_DETAILS }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(prefs.kycLevel, style = MaterialTheme.typography.labelSmall, color = ext.positive, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Theme Mode Switcher (Light, Dark, System)
        item {
            AurexCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = ext.gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val active = prefs.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_option_${mode.name}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ext.gold else ext.elevatedSurface)
                                .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                                .clickable { viewModel.setThemeMode(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (mode) {
                                    ThemeMode.DARK -> "Dark"
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.SYSTEM -> "System"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Account & Security Section
        item {
            AurexCard(contentPadding = PaddingValues(vertical = 6.dp)) {
                SettingsRow(Icons.Default.Person, "Personal Information", prefs.userName) { activeModal = ProfileModal.PERSONAL_INFO }
                SettingsRow(Icons.Default.VerifiedUser, "Account Verification (KYC)", prefs.kycLevel) { activeModal = ProfileModal.KYC_DETAILS }
                SettingsRow(Icons.Default.Security, "Security Center", "2FA · Biometrics · PIN") { activeModal = ProfileModal.SECURITY_CENTER }
                SettingsRow(Icons.Default.Devices, "Devices & Active Sessions", "${sessions.size} active") { activeModal = ProfileModal.DEVICES_SESSIONS }
                SettingsRow(Icons.Default.Lock, "Auth & Onboarding Suite", "Login / PIN / 2FA Screens") { onOpenAuthStep(AuthStep.WELCOME) }
            }
        }

        // Preferences Section
        item {
            AurexCard(contentPadding = PaddingValues(vertical = 6.dp)) {
                SettingsRow(Icons.Default.NotificationsActive, "Notification Settings", "Alerts & Orders") { activeModal = ProfileModal.NOTIF_SETTINGS }
                SettingsRow(Icons.Default.Language, "Language", prefs.language) { activeModal = ProfileModal.LANGUAGE }
                SettingsRow(Icons.Default.AttachMoney, "Currency Preference", prefs.currency) { activeModal = ProfileModal.CURRENCY }
            }
        }

        // Support & Legal Section
        item {
            AurexCard(contentPadding = PaddingValues(vertical = 6.dp)) {
                SettingsRow(Icons.Default.SupportAgent, "Customer Support & Live Chat", "24/7 Concierge") { activeModal = ProfileModal.LIVE_CHAT }
                SettingsRow(Icons.AutoMirrored.Filled.HelpOutline, "Help Center & FAQ", "Guides & Fees") { activeModal = ProfileModal.HELP_FAQ }
                SettingsRow(Icons.Default.Description, "Terms and Conditions") { activeModal = ProfileModal.TERMS }
                SettingsRow(Icons.Default.Policy, "Privacy Policy") { activeModal = ProfileModal.PRIVACY }
                SettingsRow(Icons.Default.WarningAmber, "Risk Disclosure") { activeModal = ProfileModal.RISK }
                SettingsRow(Icons.Default.Info, "About Aurex Trade", "v1.0.0") { activeModal = ProfileModal.ABOUT }
            }
        }

        // Logout Button
        item {
            AurexCard(
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                modifier = Modifier.testTag("profile_logout_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ext.negative)
                    Spacer(Modifier.width(8.dp))
                    Text("Log Out", style = MaterialTheme.typography.titleSmall, color = ext.negative, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // ---- MODALS ----
    when (activeModal) {
        ProfileModal.PERSONAL_INFO -> {
            var name by remember { mutableStateOf(prefs.userName) }
            var email by remember { mutableStateOf(prefs.userEmail) }
            var phone by remember { mutableStateOf(prefs.userPhone) }
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Personal Information") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AurexTextField(value = name, onValueChange = { name = it }, label = "Full Name")
                        AurexTextField(value = email, onValueChange = { email = it }, label = "Email")
                        AurexTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
                    }
                },
                confirmButton = {
                    GoldGradientButton(
                        text = "Save",
                        onClick = {
                            viewModel.updateProfile(name, email, phone)
                            activeModal = ProfileModal.NONE
                        }
                    )
                },
                dismissButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Cancel") } }
            )
        }

        ProfileModal.KYC_DETAILS -> {
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Account Verification (KYC)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Current Tier: ${prefs.kycLevel}", color = ext.positive, fontWeight = FontWeight.Bold)
                        Text("• Daily Crypto Withdrawal Limit: 100 BTC", style = MaterialTheme.typography.bodySmall)
                        Text("• P2P Escrow Limit: $250,000 / day", style = MaterialTheme.typography.bodySmall)
                        Text("• Futures Max Leverage: Up to 125x", style = MaterialTheme.typography.bodySmall)
                        Text("• Government ID & Liveness Check: Verified", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Done", color = ext.gold) } }
            )
        }

        ProfileModal.SECURITY_CENTER -> {
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Security Center") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecurityToggle("Biometric Login", prefs.biometricEnabled) { viewModel.setBiometric(it) }
                        SecurityToggle("Two-Factor Auth (2FA)", prefs.twoFactorEnabled) { viewModel.setTwoFactor(it) }
                        TextButton(onClick = { activeModal = ProfileModal.NONE; onOpenAuthStep(AuthStep.RESET_PASSWORD) }) {
                            Text("Change / Reset Password →", color = ext.gold)
                        }
                        TextButton(onClick = { activeModal = ProfileModal.NONE; onOpenAuthStep(AuthStep.CREATE_PIN) }) {
                            Text("Update 4-Digit Trading PIN →", color = ext.gold)
                        }
                        TextButton(onClick = { activeModal = ProfileModal.NONE; onOpenAuthStep(AuthStep.TWO_FACTOR_AUTH) }) {
                            Text("Reconfigure 2FA Authenticator QR →", color = ext.gold)
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Close", color = ext.gold) } }
            )
        }

        ProfileModal.DEVICES_SESSIONS -> {
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Active Sessions & Login History") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sessions.forEach { sess ->
                            AurexCard(contentPadding = PaddingValues(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sess.deviceName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${sess.location} · ${sess.ipAddress}", style = MonoTiny, color = ext.textSecondary)
                                        Text(sess.lastActive, style = MaterialTheme.typography.labelSmall, color = if (sess.isCurrent) ext.positive else ext.textMuted)
                                    }
                                    if (!sess.isCurrent) {
                                        TextButton(onClick = { viewModel.revokeSession(sess.id) }) {
                                            Text("Revoke", color = ext.negative)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Done", color = ext.gold) } }
            )
        }

        ProfileModal.NOTIF_SETTINGS -> {
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Notification Settings") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecurityToggle("Price Alerts", prefs.notifPriceAlerts) {
                            viewModel.updateNotificationPrefs(it, prefs.notifOrders, prefs.notifSecurity, prefs.notifPromos)
                        }
                        SecurityToggle("Order Executions", prefs.notifOrders) {
                            viewModel.updateNotificationPrefs(prefs.notifPriceAlerts, it, prefs.notifSecurity, prefs.notifPromos)
                        }
                        SecurityToggle("Security Alerts", prefs.notifSecurity) {
                            viewModel.updateNotificationPrefs(prefs.notifPriceAlerts, prefs.notifOrders, it, prefs.notifPromos)
                        }
                        SecurityToggle("Promotions & Yield", prefs.notifPromos) {
                            viewModel.updateNotificationPrefs(prefs.notifPriceAlerts, prefs.notifOrders, prefs.notifSecurity, it)
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Done", color = ext.gold) } }
            )
        }

        ProfileModal.LANGUAGE -> {
            val langs = listOf("English (US)", "English (UK)", "Español", "Français", "Deutsch", "العربية", "日本語")
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Select Language") },
                text = {
                    Column {
                        langs.forEach { lang ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setLanguage(lang)
                                        activeModal = ProfileModal.NONE
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(lang, style = MaterialTheme.typography.bodyMedium, fontWeight = if (prefs.language == lang) FontWeight.Bold else FontWeight.Normal)
                                if (prefs.language == lang) Text("Active", color = ext.gold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Close") } }
            )
        }

        ProfileModal.CURRENCY -> {
            val currencies = listOf("USD", "EUR", "GBP", "JPY", "AED", "CHF")
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Display Currency") },
                text = {
                    Column {
                        currencies.forEach { ccy ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setCurrency(ccy)
                                        activeModal = ProfileModal.NONE
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ccy, style = MaterialTheme.typography.bodyMedium, fontWeight = if (prefs.currency == ccy) FontWeight.Bold else FontWeight.Normal)
                                if (prefs.currency == ccy) Text("Selected", color = ext.gold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Close") } }
            )
        }

        ProfileModal.LIVE_CHAT -> {
            var draft by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { activeModal = ProfileModal.NONE },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Aurex Live Support Chat") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        supportMessages.takeLast(5).forEach { (sender, body, isMe) ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isMe) ext.goldContainer else ext.elevatedSurface)
                                    .padding(10.dp)
                            ) {
                                Text(sender, style = MaterialTheme.typography.labelSmall, color = ext.gold, fontWeight = FontWeight.Bold)
                                Text(body, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AurexTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                label = "Ask support...",
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    viewModel.sendSupportMessage(draft)
                                    draft = ""
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send support message", tint = ext.gold)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = ProfileModal.NONE }) { Text("Close", color = ext.gold) } }
            )
        }

        ProfileModal.HELP_FAQ -> LegalInfoDialog(
            title = "Help Center & FAQ",
            body = "Q: How does Demo Paper Mode work?\nA: Aurex starts in simulated paper trading mode with pre-funded multi-asset wallets so you can execute Spot, Futures, Stocks, Forex, and Binary trades risk-free.\n\nQ: Are internal wallet transfers free?\nA: Yes. Moving funds between Spot, Funding, Futures, and Earn wallets carries 0% fees and settles instantly.\n\nQ: How does P2P escrow protect me?\nA: Crypto is locked in Aurex escrow upon order creation and released only after payment confirmation or dispute arbitration.",
            onDismiss = { activeModal = ProfileModal.NONE }
        )

        ProfileModal.TERMS -> LegalInfoDialog(
            title = "Terms and Conditions",
            body = "By accessing Aurex Trade, you agree to operate within applicable financial regulations. Simulated paper-trading balances represent virtual training liquidity and have no cash redemption value. Real-money order routing requires verified identity tiers and regional eligibility.",
            onDismiss = { activeModal = ProfileModal.NONE }
        )

        ProfileModal.PRIVACY -> LegalInfoDialog(
            title = "Privacy Policy",
            body = "Aurex Trade stores your local preferences, portfolio ledger, and security configurations strictly on-device in encrypted application storage. We never sell personal trading telemetry to third parties.",
            onDismiss = { activeModal = ProfileModal.NONE }
        )

        ProfileModal.RISK -> LegalInfoDialog(
            title = "Risk Disclosure",
            body = "Trading cryptocurrencies, leveraged perpetual futures (up to 125x), equities, foreign exchange, and fixed-time binary options carries substantial risk of capital loss. Leverage magnifies both gains and losses. Always review liquidation prices and position sizing carefully.",
            onDismiss = { activeModal = ProfileModal.NONE }
        )

        ProfileModal.ABOUT -> LegalInfoDialog(
            title = "About Aurex Trade",
            body = "Aurex Trade v1.0.0\nInstitutional Multi-Asset Mobile Trading Terminal.\n\nEngineered with an Obsidian & Bullion Gold design system, real-time interactive Canvas financial charting, multi-wallet custody architecture, and seamless Dark, Light, and System themes.",
            onDismiss = { activeModal = ProfileModal.NONE }
        )

        ProfileModal.NONE -> Unit
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = ext.gold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                Spacer(Modifier.width(4.dp))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ext.textMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SecurityToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val ext = AurexThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = ext.gold)
        )
    }
}

@Composable
private fun LegalInfoDialog(title: String, body: String, onDismiss: () -> Unit) {
    val ext = AurexThemeTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title) },
        text = { Text(body, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = ext.gold) } }
    )
}
