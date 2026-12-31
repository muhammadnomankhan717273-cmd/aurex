package com.example.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.TradeOutcomeDialog
import com.example.ui.screens.AdvancedChartScreen
import com.example.ui.screens.AssetsWalletScreen
import com.example.ui.screens.AuthFlowContainer
import com.example.ui.screens.AuthStep
import com.example.ui.screens.CoinDetailScreen
import com.example.ui.screens.DepositScreen
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.P2POrderDetailScreen
import com.example.ui.screens.P2PTradingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.TradeHubScreen
import com.example.ui.screens.WithdrawalScreen
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel

object AurexRoutes {
    const val AUTH = "auth"
    const val AUTH_STEP = "auth_step/{step}"
    const val MAIN = "main"
    const val NOTIFICATIONS = "notifications"
    const val DEPOSIT = "deposit"
    const val WITHDRAW = "withdraw"
    const val P2P = "p2p"
    const val P2P_ORDER = "p2p_order/{orderId}"
    const val EARN = "earn"
    const val COIN_DETAIL = "coin_detail/{symbol}"
    const val ADVANCED_CHART = "advanced_chart/{symbol}"

    fun coinDetail(symbol: String) = "coin_detail/${Uri.encode(symbol)}"
    fun advancedChart(symbol: String) = "advanced_chart/${Uri.encode(symbol)}"
    fun p2pOrder(orderId: Long) = "p2p_order/$orderId"
    fun authStep(step: AuthStep) = "auth_step/${step.name}"
}

@Composable
fun AurexApp(viewModel: AurexViewModel) {
    val navController = rememberNavController()
    val outcome by viewModel.tradeOutcome.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 Home, 1 Markets, 2 Trade, 3 Assets, 4 Profile

    NavHost(
        navController = navController,
        startDestination = AurexRoutes.AUTH
    ) {
        composable(AurexRoutes.AUTH) {
            AuthFlowContainer(
                initialStep = AuthStep.SPLASH,
                viewModel = viewModel,
                onAuthComplete = {
                    navController.navigate(AurexRoutes.MAIN) {
                        popUpTo(AurexRoutes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AurexRoutes.AUTH_STEP,
            arguments = listOf(navArgument("step") { type = NavType.StringType })
        ) { backStack ->
            val stepName = backStack.arguments?.getString("step") ?: AuthStep.WELCOME.name
            val initial = runCatching { AuthStep.valueOf(stepName) }.getOrDefault(AuthStep.WELCOME)
            AuthFlowContainer(
                initialStep = initial,
                viewModel = viewModel,
                onAuthComplete = { navController.popBackStack() },
                onCancelToApp = { navController.popBackStack() }
            )
        }

        composable(AurexRoutes.MAIN) {
            MainShellScreen(
                activeTab = activeTab,
                onSelectTab = { activeTab = it },
                viewModel = viewModel,
                onOpenNotifications = { navController.navigate(AurexRoutes.NOTIFICATIONS) },
                onOpenDeposit = { navController.navigate(AurexRoutes.DEPOSIT) },
                onOpenWithdraw = { navController.navigate(AurexRoutes.WITHDRAW) },
                onOpenP2P = { navController.navigate(AurexRoutes.P2P) },
                onOpenEarn = { navController.navigate(AurexRoutes.EARN) },
                onOpenCoinDetail = { sym -> navController.navigate(AurexRoutes.coinDetail(sym)) },
                onOpenFullChart = { sym -> navController.navigate(AurexRoutes.advancedChart(sym)) },
                onOpenAuthStep = { step -> navController.navigate(AurexRoutes.authStep(step)) },
                onLogout = {
                    activeTab = 0
                    navController.navigate(AurexRoutes.AUTH) {
                        popUpTo(AurexRoutes.MAIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AurexRoutes.NOTIFICATIONS) {
            NotificationsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable(AurexRoutes.DEPOSIT) {
            DepositScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable(AurexRoutes.WITHDRAW) {
            WithdrawalScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable(AurexRoutes.P2P) {
            P2PTradingScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenOrderDetail = { orderId -> navController.navigate(AurexRoutes.p2pOrder(orderId)) }
            )
        }

        composable(
            route = AurexRoutes.P2P_ORDER,
            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
        ) { entry ->
            val orderId = entry.arguments?.getLong("orderId") ?: 1L
            P2POrderDetailScreen(
                orderId = orderId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AurexRoutes.EARN) {
            EarnScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable(
            route = AurexRoutes.COIN_DETAIL,
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { entry ->
            val sym = Uri.decode(entry.arguments?.getString("symbol") ?: "BTC")
            CoinDetailScreen(
                symbol = sym,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenFullChart = { s -> navController.navigate(AurexRoutes.advancedChart(s)) },
                onTradeAsset = { mode, s ->
                    viewModel.openTradeFor(mode, s)
                    activeTab = 2
                    navController.popBackStack(AurexRoutes.MAIN, inclusive = false)
                }
            )
        }

        composable(
            route = AurexRoutes.ADVANCED_CHART,
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { entry ->
            val sym = Uri.decode(entry.arguments?.getString("symbol") ?: "BTC")
            AdvancedChartScreen(
                symbol = sym,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onTradeAsset = { mode, s ->
                    viewModel.openTradeFor(mode, s)
                    activeTab = 2
                    navController.popBackStack(AurexRoutes.MAIN, inclusive = false)
                }
            )
        }
    }

    outcome?.let { res ->
        TradeOutcomeDialog(
            isSuccess = res.isSuccess,
            title = res.title,
            message = res.message,
            onDismiss = { viewModel.dismissOutcome() }
        )
    }
}

@Composable
private fun MainShellScreen(
    activeTab: Int,
    onSelectTab: (Int) -> Unit,
    viewModel: AurexViewModel,
    onOpenNotifications: () -> Unit,
    onOpenDeposit: () -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenP2P: () -> Unit,
    onOpenEarn: () -> Unit,
    onOpenCoinDetail: (String) -> Unit,
    onOpenFullChart: (String) -> Unit,
    onOpenAuthStep: (AuthStep) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AurexBottomNavigationBar(
                activeTab = activeTab,
                onSelectTab = onSelectTab
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (activeTab) {
                0 -> HomeScreen(
                    viewModel = viewModel,
                    onOpenNotifications = onOpenNotifications,
                    onOpenProfile = { onSelectTab(4) },
                    onOpenDeposit = onOpenDeposit,
                    onOpenWithdraw = onOpenWithdraw,
                    onOpenP2P = onOpenP2P,
                    onOpenEarn = onOpenEarn,
                    onOpenMarkets = { onSelectTab(1) },
                    onOpenAssets = { onSelectTab(3) },
                    onOpenTrade = { mode, sym ->
                        viewModel.openTradeFor(mode, sym)
                        onSelectTab(2)
                    },
                    onOpenCoinDetail = onOpenCoinDetail,
                    onOpenFullChart = onOpenFullChart
                )
                1 -> MarketsScreen(
                    viewModel = viewModel,
                    onOpenCoinDetail = onOpenCoinDetail
                )
                2 -> TradeHubScreen(
                    viewModel = viewModel,
                    onOpenFullChart = onOpenFullChart
                )
                3 -> AssetsWalletScreen(
                    viewModel = viewModel,
                    onOpenDeposit = onOpenDeposit,
                    onOpenWithdraw = onOpenWithdraw,
                    onOpenP2P = onOpenP2P,
                    onOpenEarn = onOpenEarn,
                    onOpenTradeSpot = { sym ->
                        viewModel.openTradeFor("SPOT", sym)
                        onSelectTab(2)
                    }
                )
                4 -> ProfileSettingsScreen(
                    viewModel = viewModel,
                    onOpenAuthStep = onOpenAuthStep,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun AurexBottomNavigationBar(
    activeTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val ext = AurexThemeTokens.colors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = ext.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavTabItem(
                label = "Home",
                selected = activeTab == 0,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home",
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f)
            )
            BottomNavTabItem(
                label = "Markets",
                selected = activeTab == 1,
                selectedIcon = Icons.Filled.CandlestickChart,
                unselectedIcon = Icons.Outlined.CandlestickChart,
                testTag = "nav_markets",
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f)
            )

            // Elevated Central Gold Trade Hub Shortcut
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .minimumInteractiveComponentSize()
                    .testTag("nav_trade")
                    .clickable { onSelectTab(2) },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-4).dp)
                            .size(48.dp)
                            .shadow(8.dp, CircleShape, ambientColor = ext.gold, spotColor = ext.gold)
                            .clip(CircleShape)
                            .background(ext.goldGradient)
                            .border(
                                width = if (activeTab == 2) 2.dp else 1.dp,
                                color = MaterialTheme.colorScheme.background,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapVert,
                            contentDescription = "Trade",
                            tint = ObsidianBlack,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Trade",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeTab == 2) ext.gold else ext.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            BottomNavTabItem(
                label = "Assets",
                selected = activeTab == 3,
                selectedIcon = Icons.Filled.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                testTag = "nav_assets",
                onClick = { onSelectTab(3) },
                modifier = Modifier.weight(1f)
            )
            BottomNavTabItem(
                label = "Profile",
                selected = activeTab == 4,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile",
                onClick = { onSelectTab(4) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    val tint = if (selected) ext.gold else ext.textSecondary
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
