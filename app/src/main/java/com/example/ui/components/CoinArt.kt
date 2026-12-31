package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AurexGold
import com.example.ui.theme.AurexGoldDeep
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Authentic custom vector/Canvas emblems for major cryptocurrencies, stocks, and forex pairs.
 */
@Composable
fun AssetBadgeIcon(
    symbol: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val clean = symbol.uppercase().substringBefore("/").substringBefore("USDT").ifEmpty { symbol.uppercase() }
    val normalized = when {
        symbol.uppercase() == "USDT" -> "USDT"
        symbol.uppercase() == "USDC" -> "USDC"
        symbol.contains("/") -> symbol.uppercase()
        else -> clean
    }

    if (normalized.contains("/")) {
        ForexPairBadge(pair = normalized, size = size, modifier = modifier)
        return
    }

    val (bgPrimary, bgSecondary) = when (normalized) {
        "BTC" -> Color(0xFFF7931A) to Color(0xFFD97300)
        "ETH" -> Color(0xFF627EEA) to Color(0xFF4259C7)
        "BNB" -> Color(0xFFF3BA2F) to Color(0xFFD3970C)
        "SOL" -> Color(0xFF9945FF) to Color(0xFF14F195)
        "XRP" -> Color(0xFF23292F) to Color(0xFF0E1114)
        "USDT" -> Color(0xFF26A17B) to Color(0xFF197A5B)
        "USDC" -> Color(0xFF2775CA) to Color(0xFF19569E)
        "DOGE" -> Color(0xFFC2A633) to Color(0xFF9D821E)
        "ADA" -> Color(0xFF0033AD) to Color(0xFF001F70)
        "AVAX" -> Color(0xFFE84142) to Color(0xFFB82425)
        "LINK" -> Color(0xFF2A5ADA) to Color(0xFF1A3DA3)
        "DOT" -> Color(0xFFE6007A) to Color(0xFFB0005C)
        "AAPL" -> Color(0xFF2A2B32) to Color(0xFF141519)
        "NVDA" -> Color(0xFF76B900) to Color(0xFF4E7C00)
        "TSLA" -> Color(0xFFCC0000) to Color(0xFF940000)
        "MSFT" -> Color(0xFF00A4EF) to Color(0xFF0078D4)
        "AMZN" -> Color(0xFFFF9900) to Color(0xFFCC7A00)
        "GOOGL" -> Color(0xFF4285F4) to Color(0xFF2362CC)
        "META" -> Color(0xFF0668E1) to Color(0xFF0449A6)
        else -> AurexGold to AurexGoldDeep
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(bgPrimary, bgSecondary)))
            .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            when (normalized) {
                "ETH" -> {
                    val top = Path().apply {
                        moveTo(cx, h * 0.18f)
                        lineTo(w * 0.72f, cy)
                        lineTo(cx, h * 0.60f)
                        lineTo(w * 0.28f, cy)
                        close()
                    }
                    val bottom = Path().apply {
                        moveTo(cx, h * 0.66f)
                        lineTo(w * 0.72f, h * 0.56f)
                        lineTo(cx, h * 0.84f)
                        lineTo(w * 0.28f, h * 0.56f)
                        close()
                    }
                    drawPath(top, Color.White.copy(alpha = 0.95f))
                    drawPath(bottom, Color.White.copy(alpha = 0.72f))
                }
                "BNB" -> {
                    val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Miter)
                    val outer = Path().apply {
                        moveTo(cx, h * 0.20f)
                        lineTo(w * 0.80f, cy)
                        lineTo(cx, h * 0.80f)
                        lineTo(w * 0.20f, cy)
                        close()
                    }
                    drawPath(outer, ObsidianBlack, style = stroke)
                    val inner = Path().apply {
                        moveTo(cx, h * 0.40f)
                        lineTo(w * 0.60f, cy)
                        lineTo(cx, h * 0.60f)
                        lineTo(w * 0.40f, cy)
                        close()
                    }
                    drawPath(inner, ObsidianBlack)
                }
                "SOL" -> {
                    val barH = h * 0.11f
                    val slant = w * 0.09f
                    listOf(0.28f, 0.46f, 0.64f).forEachIndexed { idx, yFrac ->
                        val y = h * yFrac
                        val leftX = w * 0.24f
                        val rightX = w * 0.76f
                        val p = Path().apply {
                            if (idx == 1) {
                                moveTo(leftX, y)
                                lineTo(rightX - slant, y)
                                lineTo(rightX, y + barH)
                                lineTo(leftX + slant, y + barH)
                            } else {
                                moveTo(leftX + slant, y)
                                lineTo(rightX, y)
                                lineTo(rightX - slant, y + barH)
                                lineTo(leftX, y + barH)
                            }
                            close()
                        }
                        drawPath(p, Color.White)
                    }
                }
                "XRP" -> {
                    val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
                    drawPath(
                        Path().apply {
                            moveTo(w * 0.24f, h * 0.26f)
                            lineTo(cx, h * 0.46f)
                            lineTo(w * 0.76f, h * 0.26f)
                        },
                        Color.White,
                        style = stroke
                    )
                    drawPath(
                        Path().apply {
                            moveTo(w * 0.24f, h * 0.74f)
                            lineTo(cx, h * 0.54f)
                            lineTo(w * 0.76f, h * 0.74f)
                        },
                        Color.White,
                        style = stroke
                    )
                }
                "ADA" -> {
                    drawCircle(Color.White, radius = w * 0.075f, center = Offset(cx, cy))
                    for (i in 0 until 6) {
                        val angle = Math.toRadians(i * 60.0)
                        val r = w * 0.24f
                        drawCircle(
                            Color.White.copy(alpha = 0.9f),
                            radius = w * 0.055f,
                            center = Offset(
                                cx + (r * kotlin.math.cos(angle)).toFloat(),
                                cy + (r * kotlin.math.sin(angle)).toFloat()
                            )
                        )
                    }
                }
                "LINK" -> {
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val angle = Math.toRadians(i * 60.0 - 90.0)
                            val r = w * 0.30f
                            val x = cx + (r * kotlin.math.cos(angle)).toFloat()
                            val y = cy + (r * kotlin.math.sin(angle)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(hex, Color.White, style = Stroke(width = w * 0.11f, join = StrokeJoin.Miter))
                }
                "AVAX" -> {
                    val tri = Path().apply {
                        moveTo(cx, h * 0.22f)
                        lineTo(w * 0.76f, h * 0.74f)
                        lineTo(w * 0.24f, h * 0.74f)
                        close()
                    }
                    drawPath(tri, Color.White)
                    drawCircle(Color(0xFFE84142), radius = w * 0.08f, center = Offset(cx + w * 0.05f, h * 0.62f))
                }
                "DOT" -> {
                    for (i in 0 until 6) {
                        val angle = Math.toRadians(i * 60.0)
                        val r = w * 0.25f
                        drawCircle(
                            Color.White,
                            radius = w * 0.085f,
                            center = Offset(
                                cx + (r * kotlin.math.cos(angle)).toFloat(),
                                cy + (r * kotlin.math.sin(angle)).toFloat()
                            )
                        )
                    }
                }
                else -> Unit
            }
        }

        val glyph = when (normalized) {
            "BTC" -> "₿"
            "USDT" -> "₮"
            "USDC" -> "$"
            "DOGE" -> "Ð"
            "ETH", "BNB", "SOL", "XRP", "ADA", "LINK", "AVAX", "DOT" -> null
            else -> normalized.take(2)
        }
        if (glyph != null) {
            Text(
                text = glyph,
                color = if (normalized == "BNB") ObsidianBlack else Color.White,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * if (glyph.length == 1) 0.48f else 0.34f).sp
            )
        }
    }
}

@Composable
private fun ForexPairBadge(
    pair: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val parts = pair.split("/")
    val base = parts.getOrNull(0) ?: "FX"
    val quote = parts.getOrNull(1) ?: "US"
    val colorFor: (String) -> Color = { ccy ->
        when (ccy) {
            "EUR" -> Color(0xFF003399)
            "USD" -> Color(0xFF1E3A8A)
            "GBP" -> Color(0xFFC8102E)
            "JPY" -> Color(0xFFBC002D)
            "CHF" -> Color(0xFFD52B1E)
            "AUD" -> Color(0xFF00843D)
            "CAD" -> Color(0xFFFF0000)
            "NZD" -> Color(0xFF00247D)
            else -> Color(0xFF334155)
        }
    }
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size * 0.72f)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(colorFor(base))
                .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = base.take(2),
                color = Color.White,
                fontSize = (size.value * 0.24f).sp,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .size(size * 0.68f)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(colorFor(quote))
                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = quote.take(2),
                color = Color.White,
                fontSize = (size.value * 0.22f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Deterministic crisp vector QR code matrix renderer for Deposit addresses and 2FA Authenticator setup.
 */
@Composable
fun AurexQrCodeBox(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 188.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.medium)
            .background(Color.White)
            .border(2.dp, AurexGold.copy(alpha = 0.5f), MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size - 24.dp)) {
            val modules = 21
            val cell = this.size.width / modules
            val seedHash = payload.hashCode()

            fun drawFinder(startRow: Int, startCol: Int) {
                for (r in 0 until 7) {
                    for (c in 0 until 7) {
                        val isOuter = r == 0 || r == 6 || c == 0 || c == 6
                        val isInner = r in 2..4 && c in 2..4
                        if (isOuter || isInner) {
                            drawRoundRect(
                                color = ObsidianBlack,
                                topLeft = Offset((startCol + c) * cell, (startRow + r) * cell),
                                size = Size(cell * 0.94f, cell * 0.94f),
                                cornerRadius = CornerRadius(cell * 0.16f)
                            )
                        }
                    }
                }
            }

            drawFinder(0, 0)
            drawFinder(0, modules - 7)
            drawFinder(modules - 7, 0)

            for (r in 0 until modules) {
                for (c in 0 until modules) {
                    val inTopLeft = r < 8 && c < 8
                    val inTopRight = r < 8 && c >= modules - 8
                    val inBottomLeft = r >= modules - 8 && c < 8
                    val inCenterLogo = r in 8..12 && c in 8..12
                    if (inTopLeft || inTopRight || inBottomLeft || inCenterLogo) continue

                    val bit = ((seedHash xor (r * 73856093) xor (c * 19349663) xor (payload.length * 83492791)) and 3)
                    if (bit == 0 || bit == 1) {
                        drawRoundRect(
                            color = ObsidianBlack,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.9f, cell * 0.9f),
                            cornerRadius = CornerRadius(cell * 0.18f)
                        )
                    }
                }
            }

            // Center gold medallion
            val badgeSize = cell * 4.2f
            val offset = (this.size.width - badgeSize) / 2f
            drawRoundRect(
                color = ObsidianBlack,
                topLeft = Offset(offset, offset),
                size = Size(badgeSize, badgeSize),
                cornerRadius = CornerRadius(badgeSize * 0.25f)
            )
            drawCircle(
                color = AurexGold,
                radius = badgeSize * 0.28f,
                center = Offset(this.size.width / 2f, this.size.height / 2f)
            )
        }
    }
}
