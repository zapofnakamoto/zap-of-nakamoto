package io.github.zapofnakamoto.design

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor

/**
 * How a zap's amount and its mark share a width: the amount drawn as [text] in [style] on at most [lines] lines, the mark [mark] big
 * beside it, or null: no room for it beside the amount (the card draws it elsewhere, or leaves it off).
 */
internal class AmountFit(val text: String, val style: TextStyle, val mark: Dp?, val lines: Int)

/**
 * The amount whole, always; the mark gives way. In this order: the amount from [style]'s size down to [minFont] beside the mark at
 * [markMax]; at [minFont], the mark smaller, down to [markMin]; no mark beside it, the amount alone on [width]; then on more lines,
 * broken only after a digit group's separator and balanced ("₿400,000," over "000", never "₿400,000,00" over "0"), two if it can,
 * as many as it takes at [minFont] if not; last, smaller than [minFont] rather than cut. Within [maxHeight] (null: any height). The
 * mark sits [gap] beside the amount. Each check keeps [SLACK] to spare, as layout rounds every part to whole pixels.
 */
@Composable
internal fun rememberAmountFit(
    amount: String,
    style: TextStyle,
    width: Dp,
    minFont: TextUnit,
    markMax: Dp,
    markMin: Dp,
    gap: Dp,
    maxHeight: Dp? = null,
): AmountFit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(amount, style, width, minFont, markMax, markMin, gap, maxHeight, density, measurer) {
        fitAmount(measurer, density, amount, style, width, minFont, markMax, markMin, gap, maxHeight)
    }
}

/** What a fit leaves unused, so that the pixels layout rounds each part to never take a line's last digit away. */
internal val SLACK = 1.dp

internal fun fitAmount(
    measurer: TextMeasurer,
    density: Density,
    amount: String,
    style: TextStyle,
    width: Dp,
    minFont: TextUnit,
    markMax: Dp,
    markMin: Dp,
    gap: Dp,
    maxHeight: Dp? = null,
): AmountFit = with(density) {
    val smallest = if (style.fontSize < minFont) style.fontSize else minFont
    // Whole sp steps from the style's size down, the minimum always last; below it, only as the very last resort.
    val sizes = (generateSequence(style.fontSize.value) { it - 1f }.takeWhile { it > smallest.value }.map { it.sp } + smallest).toList()
    val belowMinimum = generateSequence(smallest.value - 1f) { it - 1f }.takeWhile { it >= 4f }.map { it.sp }.toList()
    // The line height shrinks with the font, so lines never stand further apart than the style has them.
    fun sized(base: TextStyle, size: TextUnit) =
        base.copy(
            fontSize = size,
            lineHeight = if (base.lineHeight.isSp) base.lineHeight * (size.value / base.fontSize.value) else base.lineHeight,
        )
    fun fitsHigh(height: Int) = maxHeight == null || height <= floor((maxHeight - SLACK).toPx())
    fun oneLine(size: TextUnit): Pair<Dp, Int> =
        measurer.measure(amount, sized(style, size), softWrap = false, maxLines = 1, density = density).size
            .let { it.width.toDp() to it.height }
    fun beside(size: TextUnit, mark: Dp) = oneLine(size).let { (w, h) -> w <= width - gap - mark - SLACK && fitsHigh(h) }

    sizes.firstOrNull { beside(it, markMax) }?.let { return AmountFit(amount, sized(style, it), markMax, 1) }
    val (least, leastHeight) = oneLine(smallest)
    val room = width - gap - least - SLACK
    if (room >= markMin && fitsHigh(leastHeight)) return AmountFit(amount, sized(style, smallest), room, 1)
    sizes.firstOrNull { oneLine(it).let { (w, h) -> w <= width - SLACK && fitsHigh(h) } }
        ?.let { return AmountFit(amount, sized(style, it), null, 1) }

    val text = breakableAmount(amount)
    val wrapping = style.copy(lineBreak = LineBreak(LineBreak.Strategy.Balanced, LineBreak.Strictness.Strict, LineBreak.WordBreak.Default))
    val constraints = Constraints(maxWidth = floor((width - SLACK).toPx()).toInt().coerceAtLeast(0))
    fun lines(size: TextUnit, maxLines: Int): TextLayoutResult? =
        measurer.measure(text, sized(wrapping, size), maxLines = maxLines, constraints = constraints, density = density)
            .takeIf { !it.hasVisualOverflow && fitsHigh(it.size.height) }
    sizes.firstNotNullOfOrNull { size -> lines(size, 2)?.let { AmountFit(text, sized(wrapping, size), null, it.lineCount) } }
        ?.let { return it }
    (listOf(smallest) + belowMinimum).firstNotNullOfOrNull { size ->
        lines(size, Int.MAX_VALUE)?.let { AmountFit(text, sized(wrapping, size), null, it.lineCount) }
    }?.let { return it }
    val last = belowMinimum.lastOrNull() ?: smallest
    return AmountFit(text, sized(wrapping, last), null, Int.MAX_VALUE)
}

/**
 * [amount] with a break allowed after each separator between digits, whatever the locale writes there (",", ".", a space, a narrow
 * no-break space, "'"), and nowhere else: a space beside the currency ("400.000.000 ₿", "400 sats") turns no-break, so a group of
 * digits is never split and the currency stays with the digits beside it.
 */
internal fun breakableAmount(amount: String): String = buildString {
    amount.forEachIndexed { i, c ->
        val betweenDigits = i > 0 && i < amount.lastIndex && amount[i - 1].isDigit() && amount[i + 1].isDigit()
        append(if (c == ' ' && !betweenDigits) ' ' else c)
        if (!c.isDigit() && betweenDigits) append('​')
    }
}

/** Where a fitted amount reports how it was laid out: for tests, to see every digit drawn. */
internal val LocalAmountLayout = compositionLocalOf<((TextLayoutResult) -> Unit)?> { null }

/** The amount as [fit] has it, in [color]. */
@Composable
internal fun FittedAmount(fit: AmountFit, color: Color, modifier: Modifier = Modifier, textAlign: TextAlign = TextAlign.Start) {
    val report = LocalAmountLayout.current
    BasicText(
        fit.text,
        modifier,
        style = fit.style.copy(color = color, textAlign = textAlign),
        onTextLayout = { report?.invoke(it) },
        softWrap = fit.lines > 1,
        maxLines = fit.lines,
    )
}
