package io.github.zapofnakamoto.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt
import whitewallet.brand.ui.LocalBrandDesign
import whitewallet.brand.ui.MintMarkParams
import whitewallet.brand.ui.NotePileParams

private val PILE = RoundedCornerShape(24.dp)
private val SMALL_CARD = RoundedCornerShape(14.dp)

/**
 * A mint's zaps in the Zaps tab, as a card: the mint's name, labels and total, then its zaps as small spark cards fanned
 * out, the biggest in front with its amount (always whole), all mints' to one scale, and the range below. Certified zaps carry the gold
 * foil band ([zapFoil]). Every mint's zaps are spark: the mint's name and its mark (White Wallet's, in
 * [NotePileParams.colors]) tell them apart, and on the cards its seal behind the big bolt ([zapSeal]). Always the
 * same height, so swiping between mints keeps the page still. The whole card opens the mint's zaps, its ripple inside
 * the card's corners.
 */
@Composable
internal fun ZapPile(params: NotePileParams, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(PILE)
            .clickable(onClickLabel = params.onClickLabel, onClick = params.onClick)
            .background(colors.surfaceContainerLowest, PILE)
            .border(1.dp, colors.outlineVariant, PILE)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The cards are spark for every mint: the mark beside the name, and the seal on the cards, tell them apart.
                    if (params.mint != null)
                        LocalBrandDesign.current.components.MintMark(
                            MintMarkParams(params.pattern, params.colors, params.home, 24.dp),
                            Modifier,
                        )
                    Text(params.mint ?: params.labels, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (params.mint != null)
                    Text(
                        params.labels,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
            }
            Text(params.total, style = MaterialTheme.typography.titleMedium)
            Icon(params.openIcon, contentDescription = null, tint = colors.onSurfaceVariant)
        }
        ZapFan(params, Modifier.fillMaxWidth().padding(top = 8.dp).height(160.dp))
        // Always a line, empty or not: every mint's card is as high as the others.
        Text(
            params.range.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            minLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Up to seven zaps, the biggest in front, the others peeking out behind it, turned a little; none: one empty outline. */
@Composable
private fun ZapFan(params: NotePileParams, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier) {
        val largest = minOf(maxWidth * 0.75f, 240.dp)
        val smallest = largest * 0.6f
        val shown = params.billsMsat.take(7)
        if (shown.isEmpty()) {
            Box(
                Modifier.align(Alignment.CenterStart)
                    .size(smallest, smallest * 0.56f)
                    .border(1.5.dp, colors.outlineVariant, SMALL_CARD),
            )
            return@BoxWithConstraints
        }
        fun width(msat: Long): Dp = smallest + (largest - smallest) * sqrt(msat.toFloat() / params.largestMsat.coerceAtLeast(1))
        val front = width(shown.first())
        // The front amount whole, left of the bolt; on a small card the bolt gives way ([rememberAmountFit]).
        val amountStyle = MaterialTheme.typography.headlineSmall
        val frontHeight = front * 0.56f
        val fit = rememberAmountFit(
            params.bills.first(),
            amountStyle,
            width = front - 14.dp - frontHeight * 0.11f,
            minFont = 12.sp,
            markMax = frontHeight * 0.62f,
            markMin = 22.dp,
            gap = 8.dp,
            // Below its top padding, within the card, which cuts what reaches past it.
            maxHeight = frontHeight - 12.dp,
        )
        val step = if (shown.size > 1) minOf(56.dp, (maxWidth - front) / (shown.size - 1)) else 0.dp
        for (r in shown.indices.reversed()) {
            val w = width(shown[r])
            val h = w * 0.56f
            val fill = if (r == 0) colors.primaryContainer else lerp(colors.primaryContainer, colors.surface, 0.55f)
            val ink = colors.onPrimaryContainer.copy(alpha = if (r == 0) 1f else 0.45f)
            // The gold fades with its card, so a band behind never outshines the one in front.
            val gold = if (r == 0) colors.tertiary else lerp(colors.tertiary, colors.surface, 0.55f)
            Box(
                Modifier.offset(x = front - w + step * r, y = (maxHeight - h) / 2)
                    .size(w, h)
                    .rotate(
                        when {
                            r == 0 -> 0f
                            r % 2 == 1 -> 2.5f
                            else -> -2f
                        },
                    )
                    .shadow(2.dp, SMALL_CARD)
                    .clip(SMALL_CARD)
                    .background(fill, SMALL_CARD)
                    .zapFoil(params.billsCertified.getOrElse(r) { false }, 14.dp, gold, colors.onTertiary),
            ) {
                // The bolt big on the right, over its mint's seal (cut at the card's edge), tone on tone; on the front card as big as
                // its amount leaves room for, or none.
                val bolt = if (r == 0) fit.mark else h * 0.62f
                if (bolt != null)
                    ZapBolt(
                        ink,
                        bolt,
                        Modifier.align(Alignment.CenterEnd)
                            .padding(end = h * 0.11f)
                            .zapSeal(params.pattern, ink.copy(alpha = ink.alpha * 0.12f), bolt * 0.71f),
                    )
                // Decorative: the card is read out by its mint, labels, total and range, not by its biggest zap.
                if (r == 0)
                    FittedAmount(
                        fit,
                        colors.onPrimaryContainer,
                        Modifier.align(Alignment.TopStart)
                            .padding(start = 14.dp, top = 12.dp, end = frontHeight * 0.11f)
                            .clearAndSetSemantics {},
                    )
            }
        }
    }
}
