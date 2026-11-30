package io.github.zapofnakamoto.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawModifierNode
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import whitewallet.brand.WalletStatus
import whitewallet.brand.ui.ListIconParams
import whitewallet.brand.ui.ListIconSize
import whitewallet.brand.ui.LocalBrandDesign
import whitewallet.brand.ui.LocalReduceMotion
import whitewallet.brand.ui.MintPattern
import whitewallet.brand.ui.NoteFaceParams
import whitewallet.brand.ui.NoteFacePlace
import whitewallet.brand.ui.NoteFaceSize
import whitewallet.brand.ui.NoteStatus
import whitewallet.brand.ui.QrCodeCoverParams
import whitewallet.brand.ui.ToggleKind
import whitewallet.brand.ui.ToggleParams
import whitewallet.brand.ui.inBalance
import whitewallet.brand.ui.mintSeal

/** How the card looks: [Spark] while it is money, an outline once it isn't, ink only on paper. */
private enum class Look { Spark, Claimed, TakenBack, Paper }

private val CARD = RoundedCornerShape(24.dp)
private val COVER = RoundedCornerShape(12.dp)
private val TILE = RoundedCornerShape(8.dp)

/**
 * A zap as design/explorations/r13-spark-card.html draws it, large: a spark card with its state on top, then the amount in
 * the display font beside the mark, big on the right over its mint's seal ([zapSeal]), and below "Scan to claim" the QR code (or the cover
 * over it). The amount is always whole: it shrinks beside the mark, then the mark gives way ([rememberAmountFit]). Once
 * claimed it is a dashed outline, the money gone; taken back a solid one, the money yours again; on paper an ink outline, to save
 * ink. In the Zaps tab, a row with the card in small ([ZapRow]).
 */
@Composable
internal fun ZapNote(params: NoteFaceParams, modifier: Modifier) {
    if (params.size == NoteFaceSize.Row) return ZapRow(params, modifier)
    val reduceMotion = LocalReduceMotion.current
    val colors = MaterialTheme.colorScheme
    val look = when {
        params.place == NoteFacePlace.Paper -> Look.Paper
        params.status == NoteStatus.Spent -> Look.Claimed
        params.status == NoteStatus.TakenBack -> Look.TakenBack
        else -> Look.Spark
    }
    // Claimed while the page is open: the card empties once the mark has risen out of it (ZapMark's send). Taken back,
    // the mark doesn't move, so neither does the card wait.
    val change = if (reduceMotion) snap() else tween<Color>(300, delayMillis = if (look == Look.Claimed) 700 else 0)
    val fill by animateColorAsState(if (look == Look.Spark) colors.primaryContainer else Color.Transparent, change, label = "zap fill")
    val ink by animateColorAsState(if (look == Look.Spark) colors.onPrimaryContainer else colors.onSurface, change, label = "zap ink")
    val sealAlpha by animateFloatAsState(
        if (look == Look.Claimed) 0f else 1f,
        if (reduceMotion) snap() else tween(300, delayMillis = if (look == Look.Claimed) 700 else 0),
        label = "zap seal",
    )
    val edge = when (look) {
        Look.Spark -> Modifier
        Look.Claimed -> Modifier.dashedOutline(ink, 2.dp, 24.dp)
        Look.TakenBack -> Modifier.border(2.dp, ink, CARD)
        Look.Paper -> Modifier.border(2.5.dp, ink, CARD)
    }
    // Certified, the card carries the gold foil band while it is money; on paper the band is two fine ink lines.
    val foil = when (look) {
        Look.Spark -> Modifier.zapFoil(params.certified, 24.dp, colors.tertiary, colors.onTertiary)
        Look.Paper -> Modifier.zapFoil(params.certified, 24.dp, null, ink)
        else -> Modifier
    }
    Column(
        modifier.widthIn(min = 220.dp).background(fill, CARD).then(foil).then(edge).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        stateLine(params)?.let { StateLine(stringResource(it), dot = look == Look.Spark, pill = look == Look.TakenBack, color = ink) }
        // The amount whole, always: beside the mark while there is room, the mark smaller first, then above it ([rememberAmountFit]).
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val fit = rememberAmountFit(
                params.amount,
                MaterialTheme.typography.headlineLarge,
                maxWidth,
                minFont = 16.sp,
                markMax = 72.dp,
                markMin = 40.dp,
                gap = MARK_GAP,
            )
            AmountWithMark(
                fit,
                amount = {
                    FittedAmount(
                        fit,
                        ink.copy(alpha = if (look == Look.Claimed) 0.55f else 1f),
                        // Read as the amount, without the breaks it may carry.
                        Modifier.clearAndSetSemantics { text = AnnotatedString(params.amount) },
                        textAlign = if (fit.mark == null) TextAlign.Center else TextAlign.Start,
                    )
                },
                mark = {
                    val size = fit.mark ?: 40.dp
                    ZapMark(
                        markStatus(params),
                        size,
                        reduceMotion,
                        // The mint's seal behind the mark; once claimed it fades with the card, which is then only its outline.
                        Modifier.zapSeal(params.pattern, ink.copy(alpha = ink.alpha * 0.12f * sealAlpha), size * 0.56f),
                        celebrate = true,
                        settleFirst = true,
                        color = ink,
                    )
                },
            )
        }
        params.qrCode?.let { qrCode ->
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!params.qrCovered)
                    Text(stringResource(R.string.zap_card_scan), color = ink, style = MaterialTheme.typography.labelLarge)
                qrCode()
            }
        }
    }
}

private val MARK_GAP = 12.dp

/**
 * The amount and the mark as [fit] has them: side by side, the mark at the end and both centred on each other, or, without room
 * beside it, the mark centred above the amount. One layout for both, so the mark keeps its motion when the width changes.
 */
@Composable
private fun AmountWithMark(fit: AmountFit, amount: @Composable () -> Unit, mark: @Composable () -> Unit) {
    Layout({ amount(); mark() }, Modifier.fillMaxWidth()) { (text, face), constraints ->
        val width = constraints.maxWidth
        val markPlaced = face.measure(Constraints())
        val gap = MARK_GAP.roundToPx()
        if (fit.mark != null) {
            val textPlaced = text.measure(Constraints(maxWidth = (width - markPlaced.width - gap).coerceAtLeast(0)))
            val height = maxOf(textPlaced.height, markPlaced.height)
            layout(width, height) {
                textPlaced.placeRelative(0, (height - textPlaced.height) / 2)
                markPlaced.placeRelative(width - markPlaced.width, (height - markPlaced.height) / 2)
            }
        } else {
            val textPlaced = text.measure(Constraints(minWidth = width, maxWidth = width))
            val between = 10.dp.roundToPx()
            layout(width, markPlaced.height + between + textPlaced.height) {
                markPlaced.placeRelative((width - markPlaced.width) / 2, 0)
                textPlaced.placeRelative(0, markPlaced.height + between)
            }
        }
    }
}

/**
 * One zap in the Zaps tab: the card in small (a spark tile with the bolt, dashed while the zap is being paid or its
 * payment is unclear, turned over, ink with a spark bolt, once handed out), the amount, what is unusual about it (handed
 * out: that it waits to be claimed, and where, and the user's comment on it), and its age. A zap set aside (its mint doesn't know it) is a muted
 * tile. The tap and, while selecting, the checkbox's state are the app's.
 */
@Composable
private fun ZapRow(params: NoteFaceParams, modifier: Modifier) {
    val components = LocalBrandDesign.current.components
    val colors = MaterialTheme.colorScheme
    val busy = params.status == NoteStatus.Paying || params.status == NoteStatus.Unclear
    val waiting = params.status == NoteStatus.Waiting
    // Handed out, whatever its mint says: turned over, like its card. Else set aside (unknown to its mint): a muted tile, no foil.
    val handedOut = waiting || params.place == NoteFacePlace.Shared
    val muted = !handedOut && !params.status.inBalance
    // Ink on paper; on ink (dark, never on paper) a raised ink, so the tile still stands out.
    val turned = if (colors.surface.luminance() < 0.5f) colors.surfaceContainerHigh else colors.onSurface
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        params.selected?.let { components.Toggle(ToggleParams(ToggleKind.Checkbox, it, onCheckedChange = null, enabled = params.enabled), Modifier) }
        Box(
            Modifier.size(32.dp).then(
                when {
                    busy -> Modifier.dashedOutline(colors.onSurfaceVariant, 1.5.dp, 8.dp)
                    handedOut -> Modifier.background(turned, TILE).zapFoil(params.certified, 8.dp, colors.tertiary, colors.onTertiary)
                    muted -> Modifier.background(colors.surfaceVariant, TILE)
                    else -> Modifier.background(colors.primaryContainer, TILE).zapFoil(params.certified, 8.dp, colors.tertiary, colors.onTertiary)
                },
            ),
            contentAlignment = Alignment.Center,
        ) {
            ZapBolt(
                when {
                    busy || muted -> colors.onSurfaceVariant
                    handedOut -> colors.primaryContainer
                    else -> colors.onPrimaryContainer
                },
                18.dp,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(params.amount, style = MaterialTheme.typography.titleMedium)
            val small = MaterialTheme.typography.bodySmall
            params.statusText?.let { text ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    params.statusIcon?.let { components.ListIcon(ListIconParams(it, size = ListIconSize.Inline), Modifier) }
                    Text(text, style = small, color = colors.onSurfaceVariant)
                }
            }
            // A handed-out zap says so, like its card; it has no mint header above it, so it names the mint below.
            if (waiting) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(6.dp).background(colors.onSurfaceVariant, CircleShape))
                    Text(stringResource(R.string.zap_card_waiting), style = small, color = colors.onSurfaceVariant)
                }
            }
            if (handedOut) params.mint?.let { Text(it, style = small, color = colors.onSurfaceVariant) }
            // The user's own words on a handed-out zap (who it's for): in the text's colour, apart from what Zap says.
            params.comment?.let { Text(it, style = small, color = colors.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
        params.age?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
    }
}

/** What the card says on top: only where somebody waits for it or is about to take it. */
private fun stateLine(params: NoteFaceParams): Int? = when (params.place) {
    NoteFacePlace.Claim -> R.string.zap_card_ready
    NoteFacePlace.Shared -> when (params.status) {
        NoteStatus.Waiting -> R.string.zap_card_waiting
        NoteStatus.Spent -> R.string.zap_card_claimed
        NoteStatus.TakenBack -> R.string.zap_card_taken_back
        else -> null
    }
    else -> null
}

/**
 * The mark's face, as White Wallet's handed-out page tells it (waiting, sent once claimed, calm once back), happy on
 * the claim preview, where the zap is about to arrive; calm everywhere else.
 */
private fun markStatus(params: NoteFaceParams): WalletStatus = when (params.place) {
    NoteFacePlace.Claim -> WalletStatus.PaymentReceived(params.amountMsat)
    NoteFacePlace.Shared -> when (params.status) {
        NoteStatus.Waiting -> WalletStatus.WaitingForRecipient
        NoteStatus.Spent -> WalletStatus.Sent(params.amountMsat)
        else -> WalletStatus.Idle
    }
    else -> WalletStatus.Idle
}

/** Small capitals with a dot while the zap is money; on a spark pill once it came back. */
@Composable
private fun StateLine(text: String, dot: Boolean, pill: Boolean, color: Color) {
    val colors = MaterialTheme.colorScheme
    Row(
        if (pill) Modifier.background(colors.primaryContainer, CircleShape).padding(horizontal = 10.dp, vertical = 3.dp) else Modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val textColor = if (pill) colors.onPrimaryContainer else color
        if (dot) Box(Modifier.size(7.dp).background(textColor, CircleShape))
        Text(
            text.toUpperCase(LocaleList.current),
            color = textColor,
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.1.em),
            textAlign = TextAlign.Center,
        )
    }
}

/** The cover over the zap's code, until a tap: deep spark (gold) with a dashed edge, so it reads as part of the card. */
@Composable
internal fun ZapQrCodeCover(params: QrCodeCoverParams, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(params.size).clip(COVER).then(modifier)
            .background(colors.tertiary)
            .dashedOutline(colors.onTertiary.copy(alpha = 0.35f), 2.dp, 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            params.label,
            Modifier.padding(24.dp),
            color = colors.onTertiary,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )
    }
}

/** A dashed edge just inside the bounds, with [radius] corners. */
internal fun Modifier.dashedOutline(color: Color, width: Dp, radius: Dp) = drawBehind {
    val w = width.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = CornerRadius(radius.toPx() - w / 2),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * w, 2 * w))),
    )
}

/**
 * A certified zap's mark: a gold foil band along its bottom edge with a sheen across it, like a hologram strip; [gold]
 * null draws it as fine ink lines (paper, to save ink). Not certified: nothing. The words for a zap that isn't
 * certified stay White Wallet's.
 */
internal fun Modifier.zapFoil(certified: Boolean, radius: Dp, gold: Color?, ink: Color): Modifier =
    if (!certified) this else this then ZapFoil(radius, gold, ink)

// An element, not drawWithCache with a fresh lambda each time: the same inputs keep its node, and the band it built, on recomposition.
private data class ZapFoil(val radius: Dp, val gold: Color?, val ink: Color) : ModifierNodeElement<ZapFoilNode>() {
    override fun create() = ZapFoilNode(this)

    override fun update(node: ZapFoilNode) = node.update(this)
}

private class ZapFoilNode(private var foil: ZapFoil) : DelegatingNode() {
    private val cache = delegate(CacheDrawModifierNode { foilBand(foil) })

    fun update(foil: ZapFoil) {
        this.foil = foil
        cache.invalidateDrawCache()
    }
}

private fun CacheDrawScope.foilBand(foil: ZapFoil): DrawResult {
    val (radius, gold, ink) = foil
    val band = (size.height * 0.1f).coerceIn(5.dp.toPx(), 10.dp.toPx())
    val top = size.height - band
    val card = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius.toPx()))) }
    val sheen = Brush.linearGradient(
        0f to Color.White.copy(alpha = 0f),
        0.42f to Color.White.copy(alpha = 0f),
        0.5f to Color.White.copy(alpha = 0.45f),
        0.58f to Color.White.copy(alpha = 0f),
        1f to Color.White.copy(alpha = 0f),
        start = Offset(0f, size.height),
        end = Offset(size.width, top),
    )
    val line = maxOf(0.5.dp.toPx(), band / 14)
    return onDrawBehind {
        clipPath(card) {
            if (gold != null) {
                drawRect(gold, topLeft = Offset(0f, top), size = Size(size.width, band))
                drawRect(sheen, topLeft = Offset(0f, top), size = Size(size.width, band))
                drawLine(ink.copy(alpha = 0.25f), Offset(0f, top), Offset(size.width, top), line)
            } else {
                // On paper: a line along the band's top and one through its middle, in ink.
                for (y in listOf(top, top + band / 2)) drawLine(ink.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), line)
            }
        }
    }
}

/**
 * The zap's mint as a watermark: its seal, [radius] to its farthest point, centred on what this modifies (the mark, the bolt) and drawn
 * behind it in [color], tone on tone. Zaps stay spark for every mint: this tells the mints apart; the gold band alone says certified.
 */
internal fun Modifier.zapSeal(pattern: MintPattern, color: Color, radius: Dp): Modifier = this then ZapSeal(pattern, color, radius)

// An element, like ZapFoil: the same inputs keep the paths it built on recomposition.
private data class ZapSeal(val pattern: MintPattern, val color: Color, val radius: Dp) : ModifierNodeElement<ZapSealNode>() {
    override fun create() = ZapSealNode(this)

    override fun update(node: ZapSealNode) = node.update(this)
}

private class ZapSealNode(private var seal: ZapSeal) : DelegatingNode() {
    private val cache = delegate(
        CacheDrawModifierNode {
            val r = seal.radius.toPx()
            val draw = mintSeal(seal.pattern, Offset(size.width / 2, size.height / 2), r, maxOf(1.dp.toPx(), r / 30))
            onDrawBehind { draw(seal.color, null) }
        },
    )

    fun update(seal: ZapSeal) {
        val samePaths = seal.pattern == this.seal.pattern && seal.radius == this.seal.radius
        this.seal = seal
        // A colour that changes (the ink while the card turns) only draws again; the paths stay.
        if (samePaths) cache.invalidateDraw() else cache.invalidateDrawCache()
    }
}
