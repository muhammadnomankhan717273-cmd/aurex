package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AurexGold
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.MonoTiny
import com.example.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class OhlcvCandle(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)

enum class ChartDisplayMode(val label: String) {
    CANDLE("Candles"),
    LINE("Line"),
    AREA("Area"),
    DEPTH("Depth")
}

enum class DrawingTool(val label: String) {
    NONE("Cursor"),
    TRENDLINE("Trendline"),
    HORIZONTAL("Support/Res"),
    FIBONACCI("Fibonacci")
}

data class ChartIndicatorConfig(
    val showMa: Boolean = true,
    val showBollinger: Boolean = false,
    val showVolume: Boolean = true,
    val showRsi: Boolean = false,
    val showMacd: Boolean = false,
    val showGrid: Boolean = true
)

@Composable
fun TradingViewChart(
    candles: List<OhlcvCandle>,
    mode: ChartDisplayMode,
    indicators: ChartIndicatorConfig,
    drawingTool: DrawingTool,
    strikePrice: Double? = null,
    height: Dp = 260.dp,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    var selectedIdx by remember(candles.size) { mutableStateOf<Int?>(null) }
    var horizontalLevelFrac by remember { mutableStateOf(0.42f) }
    var trendStartFrac by remember { mutableStateOf(Offset(0.18f, 0.72f)) }
    var trendEndFrac by remember { mutableStateOf(Offset(0.84f, 0.28f)) }

    if (mode == ChartDisplayMode.DEPTH) {
        MarketDepthChart(
            midPrice = candles.lastOrNull()?.close ?: 100.0,
            height = height,
            modifier = modifier
        )
        return
    }

    val activeCandle = selectedIdx?.let { candles.getOrNull(it) } ?: candles.lastOrNull()

    Column(modifier = modifier.fillMaxWidth()) {
        // Live OHLCV HUD Strip
        if (activeCandle != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("O ${formatPrice(activeCandle.open)}", style = MonoTiny, color = ext.textSecondary)
                Text("H ${formatPrice(activeCandle.high)}", style = MonoTiny, color = ext.positive)
                Text("L ${formatPrice(activeCandle.low)}", style = MonoTiny, color = ext.negative)
                Text("C ${formatPrice(activeCandle.close)}", style = MonoTiny, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        // Main Price + Volume Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(candles, drawingTool) {
                        detectTapGestures { offset ->
                            if (drawingTool == DrawingTool.HORIZONTAL) {
                                horizontalLevelFrac = (offset.y / size.height).coerceIn(0.08f, 0.92f)
                            } else if (candles.isNotEmpty()) {
                                val idx = ((offset.x / size.width) * candles.size).toInt()
                                    .coerceIn(0, candles.lastIndex)
                                selectedIdx = if (selectedIdx == idx) null else idx
                            }
                        }
                    }
                    .pointerInput(candles, drawingTool) {
                        detectDragGestures(
                            onDragStart = { start ->
                                if (drawingTool == DrawingTool.TRENDLINE) {
                                    trendStartFrac = Offset(
                                        (start.x / size.width).coerceIn(0.02f, 0.98f),
                                        (start.y / size.height).coerceIn(0.05f, 0.95f)
                                    )
                                }
                            },
                            onDrag = { change, _ ->
                                val pos = change.position
                                when (drawingTool) {
                                    DrawingTool.TRENDLINE -> {
                                        trendEndFrac = Offset(
                                            (pos.x / size.width).coerceIn(0.02f, 0.98f),
                                            (pos.y / size.height).coerceIn(0.05f, 0.95f)
                                        )
                                    }
                                    DrawingTool.HORIZONTAL -> {
                                        horizontalLevelFrac = (pos.y / size.height).coerceIn(0.08f, 0.92f)
                                    }
                                    else -> {
                                        if (candles.isNotEmpty()) {
                                            selectedIdx = ((pos.x / size.width) * candles.size).toInt()
                                                .coerceIn(0, candles.lastIndex)
                                        }
                                    }
                                }
                            }
                        )
                    }
            ) {
                if (candles.size < 2) return@Canvas
                val chartHeight = if (indicators.showVolume) size.height * 0.78f else size.height * 0.94f
                val topPad = size.height * 0.05f
                val usableHeight = chartHeight - topPad

                val minPrice = candles.minOf { it.low }
                val maxPrice = candles.maxOf { it.high }
                val priceRange = (maxPrice - minPrice).coerceAtLeast(1e-6)

                fun priceToY(p: Double): Float {
                    val norm = ((p - minPrice) / priceRange).toFloat()
                    return topPad + usableHeight * (1f - norm)
                }

                // Grid lines
                if (indicators.showGrid) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    for (i in 1..4) {
                        val y = topPad + (usableHeight / 4f) * i
                        drawLine(
                            color = ext.cardBorder.copy(alpha = 0.45f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f,
                            pathEffect = dash
                        )
                    }
                }

                val stepX = size.width / candles.size
                val candleBodyW = (stepX * 0.62f).coerceIn(3f, 16f)

                // Volume Histogram
                if (indicators.showVolume) {
                    val maxVol = candles.maxOf { it.volume }.coerceAtLeast(1.0)
                    val volAreaTop = size.height * 0.81f
                    val volAreaH = size.height * 0.17f
                    candles.forEachIndexed { idx, c ->
                        val cx = idx * stepX + stepX / 2f
                        val h = ((c.volume / maxVol).toFloat() * volAreaH).coerceAtLeast(2f)
                        val col = if (c.close >= c.open) ext.positive.copy(alpha = 0.35f)
                        else ext.negative.copy(alpha = 0.35f)
                        drawRect(
                            color = col,
                            topLeft = Offset(cx - candleBodyW / 2f, volAreaTop + (volAreaH - h)),
                            size = Size(candleBodyW, h)
                        )
                    }
                }

                // Bollinger Bands
                if (indicators.showBollinger && candles.size >= 10) {
                    val upperPath = Path()
                    val lowerPath = Path()
                    val window = 10
                    candles.indices.forEach { i ->
                        val start = max(0, i - window + 1)
                        val slice = candles.subList(start, i + 1).map { it.close }
                        val mean = slice.average()
                        val variance = slice.map { (it - mean) * (it - mean) }.average()
                        val std = sqrt(variance)
                        val x = i * stepX + stepX / 2f
                        val yUp = priceToY(mean + 2 * std)
                        val yLow = priceToY(mean - 2 * std)
                        if (i == 0) {
                            upperPath.moveTo(x, yUp)
                            lowerPath.moveTo(x, yLow)
                        } else {
                            upperPath.lineTo(x, yUp)
                            lowerPath.lineTo(x, yLow)
                        }
                    }
                    drawPath(upperPath, InfoBlue.copy(alpha = 0.7f), style = Stroke(width = 1.4.dp.toPx()))
                    drawPath(lowerPath, InfoBlue.copy(alpha = 0.7f), style = Stroke(width = 1.4.dp.toPx()))
                }

                // Main Series
                when (mode) {
                    ChartDisplayMode.CANDLE -> {
                        candles.forEachIndexed { idx, c ->
                            val cx = idx * stepX + stepX / 2f
                            val isUp = c.close >= c.open
                            val color = if (isUp) ext.positive else ext.negative
                            val yHigh = priceToY(c.high)
                            val yLow = priceToY(c.low)
                            val yOpen = priceToY(c.open)
                            val yClose = priceToY(c.close)

                            drawLine(
                                color = color,
                                start = Offset(cx, yHigh),
                                end = Offset(cx, yLow),
                                strokeWidth = 1.5.dp.toPx()
                            )
                            val bodyTop = min(yOpen, yClose)
                            val bodyHeight = abs(yClose - yOpen).coerceAtLeast(2.dp.toPx())
                            drawRect(
                                color = color,
                                topLeft = Offset(cx - candleBodyW / 2f, bodyTop),
                                size = Size(candleBodyW, bodyHeight)
                            )
                        }
                    }
                    ChartDisplayMode.LINE, ChartDisplayMode.AREA -> {
                        val linePath = Path()
                        val areaPath = Path()
                        candles.forEachIndexed { idx, c ->
                            val x = idx * stepX + stepX / 2f
                            val y = priceToY(c.close)
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                areaPath.moveTo(x, chartHeight)
                                areaPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                areaPath.lineTo(x, y)
                            }
                        }
                        if (mode == ChartDisplayMode.AREA) {
                            areaPath.lineTo(size.width, chartHeight)
                            areaPath.close()
                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    listOf(AurexGold.copy(alpha = 0.32f), Color.Transparent),
                                    startY = topPad,
                                    endY = chartHeight
                                )
                            )
                        }
                        drawPath(
                            path = linePath,
                            color = AurexGold,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    ChartDisplayMode.DEPTH -> Unit
                }

                // Moving Averages (MA7 gold, MA20 blue)
                if (indicators.showMa && candles.size >= 7) {
                    val ma7 = Path()
                    val ma20 = Path()
                    candles.indices.forEach { i ->
                        val x = i * stepX + stepX / 2f
                        val avg7 = candles.subList(max(0, i - 6), i + 1).map { it.close }.average()
                        val avg20 = candles.subList(max(0, i - 19), i + 1).map { it.close }.average()
                        val y7 = priceToY(avg7)
                        val y20 = priceToY(avg20)
                        if (i == 0) {
                            ma7.moveTo(x, y7)
                            ma20.moveTo(x, y20)
                        } else {
                            ma7.lineTo(x, y7)
                            ma20.lineTo(x, y20)
                        }
                    }
                    drawPath(ma7, AurexGold.copy(alpha = 0.85f), style = Stroke(width = 1.4.dp.toPx()))
                    drawPath(ma20, WarningAmber.copy(alpha = 0.7f), style = Stroke(width = 1.2.dp.toPx()))
                }

                // Binary strike price line if active
                if (strikePrice != null) {
                    val sy = priceToY(strikePrice).coerceIn(topPad, chartHeight)
                    drawLine(
                        color = AurexGold,
                        start = Offset(0f, sy),
                        end = Offset(size.width, sy),
                        strokeWidth = 1.8.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }

                // Drawing Tools Overlays
                when (drawingTool) {
                    DrawingTool.TRENDLINE -> {
                        val s = Offset(trendStartFrac.x * size.width, trendStartFrac.y * size.height)
                        val e = Offset(trendEndFrac.x * size.width, trendEndFrac.y * size.height)
                        drawLine(AurexGold, s, e, strokeWidth = 2.dp.toPx())
                        drawCircle(AurexGold, 5.dp.toPx(), s)
                        drawCircle(AurexGold, 5.dp.toPx(), e)
                    }
                    DrawingTool.HORIZONTAL -> {
                        val y = horizontalLevelFrac * size.height
                        drawLine(
                            color = AurexGold,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                        )
                    }
                    DrawingTool.FIBONACCI -> {
                        val levels = listOf(0.236f, 0.382f, 0.5f, 0.618f, 0.786f)
                        levels.forEach { lv ->
                            val y = topPad + usableHeight * lv
                            drawLine(
                                color = InfoBlue.copy(alpha = 0.65f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }
                    }
                    DrawingTool.NONE -> Unit
                }

                // Crosshair
                selectedIdx?.let { idx ->
                    val c = candles.getOrNull(idx) ?: return@let
                    val cx = idx * stepX + stepX / 2f
                    val cy = priceToY(c.close)
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    drawLine(ext.gold.copy(alpha = 0.7f), Offset(cx, 0f), Offset(cx, size.height), 1.dp.toPx(), pathEffect = dash)
                    drawLine(ext.gold.copy(alpha = 0.7f), Offset(0f, cy), Offset(size.width, cy), 1.dp.toPx(), pathEffect = dash)
                    drawCircle(ext.gold, 4.dp.toPx(), Offset(cx, cy))
                }
            }

            // Last Price Tag Pill
            candles.lastOrNull()?.let { last ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AurexGold)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = formatPrice(last.close),
                        style = MonoTiny,
                        color = Color(0xFF0B0B0D)
                    )
                }
            }
        }

        // RSI Sub-pane
        if (indicators.showRsi && candles.size > 14) {
            Spacer(Modifier.height(8.dp))
            RsiSubChart(candles = candles)
        }

        // MACD Sub-pane
        if (indicators.showMacd && candles.size > 20) {
            Spacer(Modifier.height(8.dp))
            MacdSubChart(candles = candles)
        }
    }
}

@Composable
private fun RsiSubChart(candles: List<OhlcvCandle>) {
    val ext = AurexThemeTokens.colors
    val rsiSeries = remember(candles) { computeRsiSeries(candles) }
    val latest = rsiSeries.lastOrNull() ?: 50.0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Text(
            text = "RSI(14)  ${String.format(Locale.US, "%.2f", latest)}",
            style = MonoTiny,
            color = InfoBlue
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            if (rsiSeries.size < 2) return@Canvas
            val y70 = size.height * 0.30f
            val y30 = size.height * 0.70f
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            drawLine(ext.negative.copy(alpha = 0.4f), Offset(0f, y70), Offset(size.width, y70), 1f, pathEffect = dash)
            drawLine(ext.positive.copy(alpha = 0.4f), Offset(0f, y30), Offset(size.width, y30), 1f, pathEffect = dash)
            val path = Path()
            val step = size.width / (rsiSeries.size - 1)
            rsiSeries.forEachIndexed { i, v ->
                val x = i * step
                val y = size.height * (1f - (v.toFloat() / 100f))
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, InfoBlue, style = Stroke(width = 1.6.dp.toPx()))
        }
    }
}

@Composable
private fun MacdSubChart(candles: List<OhlcvCandle>) {
    val ext = AurexThemeTokens.colors
    val hist = remember(candles) { computeMacdHistogram(candles) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Text(
            text = "MACD(12,26,9)  ${String.format(Locale.US, "%.4f", hist.lastOrNull() ?: 0.0)}",
            style = MonoTiny,
            color = AurexGold
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            if (hist.isEmpty()) return@Canvas
            val midY = size.height / 2f
            val maxAbs = hist.maxOf { abs(it) }.coerceAtLeast(1e-6)
            val barW = (size.width / hist.size) * 0.65f
            val step = size.width / hist.size
            drawLine(ext.cardBorder, Offset(0f, midY), Offset(size.width, midY), 1f)
            hist.forEachIndexed { i, v ->
                val barH = ((abs(v) / maxAbs).toFloat() * (size.height * 0.44f)).coerceAtLeast(1.5f)
                val x = i * step + step * 0.15f
                val top = if (v >= 0) midY - barH else midY
                drawRect(
                    color = if (v >= 0) ext.positive else ext.negative,
                    topLeft = Offset(x, top),
                    size = Size(barW, barH)
                )
            }
        }
    }
}

@Composable
private fun MarketDepthChart(
    midPrice: Double,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val ext = AurexThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midX = size.width / 2f
            val bidPath = Path().apply {
                moveTo(0f, size.height)
                lineTo(0f, size.height * 0.18f)
                lineTo(midX * 0.35f, size.height * 0.32f)
                lineTo(midX * 0.62f, size.height * 0.56f)
                lineTo(midX * 0.85f, size.height * 0.78f)
                lineTo(midX - 4f, size.height * 0.94f)
                lineTo(midX - 4f, size.height)
                close()
            }
            val askPath = Path().apply {
                moveTo(midX + 4f, size.height)
                lineTo(midX + 4f, size.height * 0.92f)
                lineTo(midX + midX * 0.22f, size.height * 0.72f)
                lineTo(midX + midX * 0.50f, size.height * 0.50f)
                lineTo(midX + midX * 0.76f, size.height * 0.28f)
                lineTo(size.width, size.height * 0.14f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(bidPath, ext.positive.copy(alpha = 0.26f))
            drawPath(bidPath, ext.positive, style = Stroke(width = 2.dp.toPx()))
            drawPath(askPath, ext.negative.copy(alpha = 0.26f))
            drawPath(askPath, ext.negative, style = Stroke(width = 2.dp.toPx()))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Bids (Buy Depth)", style = MonoTiny, color = ext.positive)
            Text("Mid ${formatPrice(midPrice)}", style = MonoTiny, color = AurexGold)
            Text("Asks (Sell Depth)", style = MonoTiny, color = ext.negative)
        }
    }
}

private fun computeRsiSeries(candles: List<OhlcvCandle>, period: Int = 14): List<Double> {
    if (candles.size <= period) return List(candles.size) { 50.0 }
    val out = MutableList(candles.size) { 50.0 }
    var gainSum = 0.0
    var lossSum = 0.0
    for (i in 1..period) {
        val diff = candles[i].close - candles[i - 1].close
        if (diff >= 0) gainSum += diff else lossSum -= diff
    }
    var avgGain = gainSum / period
    var avgLoss = lossSum / period
    for (i in period until candles.size) {
        if (i > period) {
            val diff = candles[i].close - candles[i - 1].close
            val gain = if (diff > 0) diff else 0.0
            val loss = if (diff < 0) -diff else 0.0
            avgGain = (avgGain * (period - 1) + gain) / period
            avgLoss = (avgLoss * (period - 1) + loss) / period
        }
        val rs = if (avgLoss == 0.0) 100.0 else avgGain / avgLoss
        out[i] = 100.0 - (100.0 / (1.0 + rs))
    }
    return out
}

private fun computeMacdHistogram(candles: List<OhlcvCandle>): List<Double> {
    val closes = candles.map { it.close }
    fun ema(period: Int): List<Double> {
        val k = 2.0 / (period + 1)
        val res = mutableListOf<Double>()
        closes.forEachIndexed { idx, v ->
            val prev = res.lastOrNull() ?: v
            res.add(if (idx == 0) v else v * k + prev * (1 - k))
        }
        return res
    }
    val fast = ema(12)
    val slow = ema(26)
    val macdLine = fast.indices.map { fast[it] - slow[it] }
    val kSig = 2.0 / 10.0
    val signal = mutableListOf<Double>()
    macdLine.forEachIndexed { idx, v ->
        val prev = signal.lastOrNull() ?: v
        signal.add(if (idx == 0) v else v * kSig + prev * (1 - kSig))
    }
    return macdLine.indices.map { macdLine[it] - signal[it] }
}
