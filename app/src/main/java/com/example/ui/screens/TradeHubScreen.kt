package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DemoEnvironmentBanner
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel

@Composable
fun TradeHubScreen(
    viewModel: AurexViewModel,
    onOpenFullChart: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val mode by viewModel.selectedTradeMode.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    val modes = listOf(
        "SPOT" to "Spot",
        "FUTURES" to "Futures",
        "STOCKS" to "Stocks",
        "FOREX" to "Forex",
        "BINARY" to "Binary"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            DemoEnvironmentBanner(
                isDemoMode = prefs.isDemoMode,
                onToggleMode = { viewModel.setDemoMode(!prefs.isDemoMode) }
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(modes) { (key, label) ->
                val active = mode == key
                Box(
                    modifier = Modifier
                        .testTag("trade_mode_$key")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ext.gold else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (active) ext.gold else ext.cardBorder, RoundedCornerShape(10.dp))
                        .clickable { viewModel.setTradeMode(key) }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (mode) {
                "SPOT" -> SpotTradeSection(viewModel = viewModel, onOpenFullChart = onOpenFullChart)
                "FUTURES" -> FuturesTradeSection(viewModel = viewModel, onOpenFullChart = onOpenFullChart)
                "STOCKS" -> StocksTradeSection(viewModel = viewModel, onOpenFullChart = onOpenFullChart)
                "FOREX" -> ForexTradeSection(viewModel = viewModel, onOpenFullChart = onOpenFullChart)
                "BINARY" -> BinaryTradeSection(viewModel = viewModel, onOpenFullChart = onOpenFullChart)
                else -> SpotTradeSection(viewModel = viewModel, onOpenFullChart = onOpenFullChart)
            }
        }
    }
}
