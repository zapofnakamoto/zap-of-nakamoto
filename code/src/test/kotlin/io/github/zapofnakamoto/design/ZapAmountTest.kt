package io.github.zapofnakamoto.design

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import whitewallet.brand.ui.MintPattern
import whitewallet.brand.ui.NoteColors
import whitewallet.brand.ui.NoteFaceParams
import whitewallet.brand.ui.NoteFacePlace
import whitewallet.brand.ui.NoteFaceSize
import whitewallet.brand.ui.NotePileParams
import whitewallet.brand.ui.NoteStatus

// Native graphics: real text widths, which the fit is about. 420 dpi, a common phone's, so dp don't land on whole pixels.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "420dpi")
class ZapAmountTest {
    @get:Rule val compose = createComposeRule()

    private val style = TextStyle(fontSize = 24.sp, lineHeight = 32.sp)
    private val big = "₿400,000,000"

    private fun measuring(): Pair<TextMeasurer, Density> {
        lateinit var measurer: TextMeasurer
        lateinit var density: Density
        compose.setContent {
            measurer = rememberTextMeasurer()
            density = LocalDensity.current
        }
        compose.waitForIdle()
        return measurer to density
    }

    private fun fit(measurer: TextMeasurer, density: Density, amount: String, width: Dp, maxHeight: Dp? = null) =
        fitAmount(measurer, density, amount, style, width, minFont = 12.sp, markMax = 80.dp, markMin = 22.dp, gap = 8.dp, maxHeight)

    /** Every digit drawn, in order, none cut: what a laid-out amount shows. */
    private fun assertWhole(amount: String, layout: TextLayoutResult) {
        assertFalse("$amount overflows: ${layout.size}", layout.hasVisualOverflow)
        val text = layout.layoutInput.text.text
        val shown = (0 until layout.lineCount).joinToString("") { text.substring(layout.getLineStart(it), layout.getLineEnd(it)) }
        assertEquals(amount.filter { it.isDigit() }, shown.filter { it.isDigit() })
    }

    @Test
    fun `a break is allowed only after a separator between digits, whatever the locale writes there`() {
        assertEquals("₿400,​000,​000", breakableAmount("₿400,000,000"))
        // German: the space before the currency turns no-break, so "₿" never stands alone on a line.
        assertEquals("400.​000.​000 ₿", breakableAmount("400.000.000 ₿"))
        assertEquals("400 ​000 sats", breakableAmount("400 000 sats"))
        assertEquals("1 ​000 ₿", breakableAmount("1 000 ₿"))
        assertEquals("1'​000'​000", breakableAmount("1'000'000"))
        assertEquals("٤٠٠٬​٠٠٠", breakableAmount("٤٠٠٬٠٠٠"))
        assertEquals("₿1", breakableAmount("₿1"))
    }

    @Test
    fun `the amount shrinks first, then the mark gives way, then the mark goes, and only then the amount takes more lines`() {
        val (measurer, density) = measuring()
        val wide = fit(measurer, density, "₿1", 300.dp)
        assertEquals(80.dp, wide.mark)
        assertEquals(24.sp, wide.style.fontSize)

        val widths = (400 downTo 40 step 2).map { it.dp }
        val fits = widths.map { fit(measurer, density, big, it) }
        // Narrower never brings the mark back, nor fewer lines.
        fits.zipWithNext().forEach { (wider, narrower) ->
            if (wider.mark == null) assertNull(narrower.mark)
            assertTrue(narrower.lines >= wider.lines)
        }
        val shrunk = fits.first { it.mark != null && it.mark < 80.dp }
        assertEquals("the mark only gives way once the amount is at its smallest", 12.sp, shrunk.style.fontSize)
        assertTrue("there is a width with the amount alone on one line", fits.any { it.mark == null && it.lines == 1 })
        assertTrue("narrow enough, the amount takes two lines", fits.any { it.lines == 2 })
        // The line height shrinks with the font.
        assertEquals(16.sp, fits.first { it.style.fontSize == 12.sp }.style.lineHeight)
    }

    @Test
    fun `within a height, the amount gets smaller than its minimum rather than cut`() {
        val (measurer, density) = measuring()
        val large = Density(density.density, fontScale = 2f)
        val fit = fit(measurer, large, big, 70.dp, maxHeight = 40.dp)
        assertTrue(fit.style.fontSize < 12.sp)
        val layout = measurer.measure(
            fit.text,
            fit.style,
            maxLines = fit.lines,
            constraints = Constraints(maxWidth = with(large) { 70.dp.roundToPx() }, maxHeight = with(large) { 40.dp.roundToPx() }),
            density = large,
        )
        assertWhole(big, layout)
    }

    /** One composition for many cases, as a test may set its content once: each case drawn in turn, and how its amount was laid out. */
    private fun renderEach(cases: List<Pair<Float, @Composable () -> Unit>>, check: (Int, TextLayoutResult) -> Unit) {
        var case by mutableStateOf(0)
        val layouts = mutableMapOf<Int, TextLayoutResult>()
        compose.setContent {
            val (fontScale, content) = cases[case]
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale),
                LocalAmountLayout provides { layouts[case] = it },
            ) { MaterialTheme { key(case) { content() } } }
        }
        cases.indices.forEach { i ->
            case = i
            compose.waitForIdle()
            check(i, checkNotNull(layouts[i]) { "case $i: not laid out" })
        }
    }

    private fun card(amount: String) =
        NoteFaceParams(
            NoteFaceSize.Large,
            amount = amount,
            amountMsat = 400_000_000_000,
            place = NoteFacePlace.Claim,
            certified = true,
            pattern = MintPattern.of("mint.example"),
        )

    private fun pile(amount: String) =
        NotePileParams(
            mint = "mint.example",
            labels = "Home mint",
            labelLines = 1,
            total = amount,
            totalMsat = 400_000_000_000,
            range = null,
            outsideBalance = null,
            bills = listOf(amount),
            billsMsat = listOf(400_000_000_000),
            billsCertified = listOf(true),
            billsStatus = listOf(NoteStatus.Ready),
            frontIcon = null,
            // Another mint holds a far bigger zap: this mint's front card is drawn at its smallest.
            largestMsat = 400_000_000_000_000,
            colors = NoteColors(Color.Yellow, Color.Black),
            home = true,
            trusted = true,
            openIcon = ColorPainter(Color.Black),
            onClick = {},
            onClickLabel = "Open",
            pattern = MintPattern.of("mint.example"),
        )

    @Test
    fun `the large card shows every digit, at any font size, on its narrowest width and a phone's`() {
        val cases = listOf(1f, 1.3f, 2f).flatMap { scale ->
            listOf(220.dp, 360.dp).flatMap { width -> listOf(big, "400.000.000 ₿", "₿1").map { Triple(scale, width, it) } }
        }
        renderEach(cases.map { (scale, width, amount) -> scale to @Composable { ZapNote(card(amount), Modifier.width(width)) } }) { i, layout ->
            assertWhole(cases[i].third, layout)
        }
    }

    @Test
    fun `the pile's smallest front card shows every digit, at any font size`() {
        val cases = listOf(1f, 1.3f, 2f).flatMap { scale ->
            listOf(280.dp, 360.dp).flatMap { width -> listOf(big, "₿10,000,000", "₿1").map { Triple(scale, width, it) } }
        }
        renderEach(cases.map { (scale, width, amount) -> scale to @Composable { ZapPile(pile(amount), Modifier.width(width)) } }) { i, layout ->
            assertWhole(cases[i].third, layout)
        }
    }
}
