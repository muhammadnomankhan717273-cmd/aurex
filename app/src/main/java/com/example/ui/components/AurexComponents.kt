package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AurexGold
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.ObsidianBlack
import java.util.Locale
import kotlin.math.abs

fun formatCurrency(value: Double, symbol: String = "$", decimals: Int = 2): String {
    val sign = if (value < 0) "-" else ""
    val formatted = String.format(Locale.US, "%,.${decimals}f", abs(value))
    return "$sign$symbol$formatted"
}

fun formatPrice(price: Double): String = when {
    price >= 1000.0 -> String.format(Locale.US, "%,.2f", price)
    price >= 1.0 -> String.format(Locale.US, "%.4f", price)
    else -> String.format(Locale.US, "%.5f", price)
}

fun formatPercent(pct: Double): String {
    val sign = if (pct >= 0) "+" else ""
    return "$sign${String.format(Locale.US, "%.2f", pct)}%"
}

@Composable
fun AurexCard(
    modifier: Modifier = Modifier,
    useGoldGradient: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = AurexThemeTokens.colors
    val shape = MaterialTheme.shapes.large
    val baseModifier = modifier
        .clip(shape)
        .then(
            if (useGoldGradient) Modifier.background(ext.obsidianGoldGradient)
            else Modifier.background(MaterialTheme.colorScheme.surface)
        )
        .border(
            width = 1.dp,
            color = if (useGoldGradient) ext.gold.copy(alpha = 0.28f) else ext.cardBorder,
            shape = shape
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun GoldGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val ext = AurexThemeTokens.colors
    val shape = MaterialTheme.shapes.medium
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(
                if (enabled) ext.goldGradient
                else Brush.horizontalGradient(listOf(ext.cardBorder, ext.cardBorder))
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) ObsidianBlack else ext.textMuted,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MarketActionButton(
    text: String,
    isPositive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val ext = AurexThemeTokens.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPositive) ext.positive else ext.negative,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AurexOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val ext = AurexThemeTokens.colors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ext.cardBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AurexTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("top_bar_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AurexThemeTokens.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
    }
}

@Composable
fun DemoEnvironmentBanner(
    isDemoMode: Boolean,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    val accent = if (isDemoMode) ext.gold else ext.negative
    val bg = if (isDemoMode) ext.goldContainer else ext.negativeContainer
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("environment_mode_banner")
            .clickable(onClick = onToggleMode),
        color = bg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isDemoMode) Icons.Default.Shield else Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isDemoMode) "DEMO PAPER MODE · Simulated Liquidity" else "REAL-MONEY PREVIEW · Live Execution Locked",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ext.isDark || !isDemoMode) accent else ObsidianBlack,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (isDemoMode) "Switch" else "Back to Demo",
                style = MaterialTheme.typography.labelSmall,
                color = if (ext.isDark || !isDemoMode) accent else ObsidianBlack,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PercentChangePill(
    changePercent: Double,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    val isUp = changePercent >= 0
    val bg by animateColorAsState(
        targetValue = if (isUp) ext.positiveContainer else ext.negativeContainer,
        label = "pctBg"
    )
    val fg = if (isUp) ext.positive else ext.negative
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formatPercent(changePercent),
            style = MonoPriceSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PercentageChipRow(
    selectedPct: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(25, 50, 75, 100).forEach { pct ->
            val selected = selectedPct == pct
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) ext.gold else ext.elevatedSurface)
                    .border(
                        1.dp,
                        if (selected) ext.gold else ext.cardBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelect(pct) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$pct%",
                    style = MonoTiny,
                    color = if (selected) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AurexSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    val ext = AurexThemeTokens.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        placeholder = {
            Text(text = placeholder, style = MaterialTheme.typography.bodyMedium, color = ext.textMuted)
        },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = ext.textSecondary)
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ext.gold,
            unfocusedBorderColor = ext.cardBorder,
            focusedContainerColor = ext.elevatedSurface,
            unfocusedContainerColor = ext.elevatedSurface,
            cursorColor = ext.gold
        )
    )
}

@Composable
fun AurexTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    suffix: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    testTag: String? = null
) {
    val ext = AurexThemeTokens.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = ext.textMuted) }
        } else null,
        suffix = if (suffix != null) {
            { Text(suffix, style = MonoPriceSmall, color = ext.textSecondary) }
        } else null,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ext.gold,
            unfocusedBorderColor = ext.cardBorder,
            focusedLabelColor = if (ext.isDark) ext.gold else MaterialTheme.colorScheme.onSurface,
            focusedContainerColor = ext.elevatedSurface,
            unfocusedContainerColor = ext.elevatedSurface,
            cursorColor = ext.gold
        )
    )
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (ext.isDark) ext.gold else ext.goldDeep,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun MiniSparkline(
    points: List<Double>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    val strokeColor = if (isPositive) ext.positive else ext.negative
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val min = points.minOrNull() ?: 0.0
        val max = points.maxOrNull() ?: 1.0
        val range = (max - min).coerceAtLeast(1e-6)
        val stepX = size.width / (points.size - 1)
        val path = Path()
        val fill = Path()
        points.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - min) / range).toFloat() * (size.height * 0.82f) - size.height * 0.09f
            if (idx == 0) {
                path.moveTo(x, y)
                fill.moveTo(x, size.height)
                fill.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo(size.width, size.height)
        fill.close()
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(listOf(strokeColor.copy(alpha = 0.25f), Color.Transparent))
        )
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

data class OrderBookLevel(val price: Double, val quantity: Double, val depthRatio: Float)

@Composable
fun OrderBookColumn(
    asks: List<OrderBookLevel>,
    bids: List<OrderBookLevel>,
    currentPrice: Double,
    isPricePositive: Boolean,
    onSelectPrice: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Price", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
            Text("Amount", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
        }
        Spacer(Modifier.height(6.dp))
        asks.take(6).reversed().forEach { level ->
            OrderBookRow(level = level, isBid = false, onClick = { onSelectPrice(level.price) })
        }
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(ext.elevatedSurface)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = formatPrice(currentPrice),
                style = MonoPriceMedium,
                color = if (isPricePositive) ext.positive else ext.negative,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "≈ ${formatCurrency(currentPrice)}",
                style = MonoTiny,
                color = ext.textMuted
            )
        }
        Spacer(Modifier.height(6.dp))
        bids.take(6).forEach { level ->
            OrderBookRow(level = level, isBid = true, onClick = { onSelectPrice(level.price) })
        }
    }
}

@Composable
private fun OrderBookRow(
    level: OrderBookLevel,
    isBid: Boolean,
    onClick: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val color = if (isBid) ext.positive else ext.negative
    val depthColor = if (isBid) ext.positiveDepth else ext.negativeDepth
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(level.depthRatio.coerceIn(0.08f, 1f))
                .fillMaxHeight()
                .align(Alignment.CenterEnd)
                .background(depthColor)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = formatPrice(level.price), style = MonoTiny, color = color)
            Text(
                text = String.format(Locale.US, "%.3f", level.quantity),
                style = MonoTiny,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AllocationDonutChart(
    segments: List<Pair<Color, Float>>,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp
) {
    val ext = AurexThemeTokens.colors
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeW = 18.dp.toPx()
            val inset = strokeW / 2f
            val arcSize = Size(this.size.width - strokeW, this.size.height - strokeW)
            var startAngle = -90f
            val total = segments.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(1f)
            if (segments.isEmpty()) {
                drawArc(
                    color = ext.cardBorder,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                )
            } else {
                segments.forEach { (color, value) ->
                    val sweep = (value / total) * 360f
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ext.textSecondary
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(ext.goldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ext.gold, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = ext.textSecondary
        )
    }
}

@Composable
fun TradeOutcomeDialog(
    isSuccess: Boolean,
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = if (isSuccess) ext.positive else ext.negative,
                modifier = Modifier.size(40.dp)
            )
        },
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary
            )
        },
        confirmButton = {
            GoldGradientButton(
                text = "Done",
                onClick = onDismiss,
                testTag = "outcome_dialog_done"
            )
        }
    )
}
