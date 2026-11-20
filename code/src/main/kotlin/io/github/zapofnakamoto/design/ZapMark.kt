package io.github.zapofnakamoto.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import whitewallet.brand.WalletEvent
import whitewallet.brand.WalletStatus
import whitewallet.brand.ui.LocalWalletEvents

/**
 * The mark (design/DESIGN.md "The mark", "States", "Motion"): a chubby bolt with a face cut out of it, which shows
 * how things are going. Drawn in [color], by default the theme's primary (ink on light, spark on dark), in a box of
 * [size].
 *
 * [status] picks the face and, when it changes, the motion: a payment arriving drops the bolt in (Happy), one going
 * out lifts it away and back (Focus, then Rest), a problem shakes it (Oops), work on the wallet pulses it (Working),
 * and while nothing happens (Idle) it floats and now and then glances aside, a little up or down.
 * With [settleFirst] the first status is
 * shown as it ends, without its motion: for a mark that shows how something already is. With [followEvents] the mark
 * also reacts to payments anywhere in the app (the wallet tab). With [reduceMotion] nothing moves; only the face
 * changes.
 */
@Composable
internal fun ZapMark(
    status: WalletStatus,
    size: Dp,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    followEvents: Boolean = false,
    celebrate: Boolean = false,
    settleFirst: Boolean = false,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    // In a preview or a screenshot (inspection mode) the random moments come from a fixed seed, so the same code draws the same mark.
    val inspecting = LocalInspectionMode.current
    val random = remember(inspecting) { if (inspecting) Random(0) else Random.Default }
    val motion = remember { MarkMotion(settleFirst, random) }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    motion.reduceMotion = reduceMotion
    motion.celebrate = celebrate
    // On the wallet tab the mark is what tells of a payment, so it buzzes; elsewhere the screen does.
    motion.onArrived = { if (followEvents) haptics.performHapticFeedback(HapticFeedbackType.Confirm) }

    LaunchedEffect(status) { motion.show(status) }
    if (followEvents) {
        val events = LocalWalletEvents.current
        LaunchedEffect(events) {
            events.collect { event ->
                scope.launch {
                    when (event) {
                        is WalletEvent.PaymentReceived -> {
                            motion.receive()
                            delay(HAPPY_FOR_MILLIS)
                            motion.show(status)
                        }
                        is WalletEvent.PaymentSent -> motion.send()
                        else -> Unit
                    }
                }
            }
        }
    }
    // Idle blink: the open dots close for a moment, about every three seconds; one blink in five is a double.
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) return@LaunchedEffect
        while (true) {
            delay(2_600L + random.nextLong(800))
            motion.blink()
            if (random.nextInt(5) == 0) {
                delay(120)
                motion.blink()
            }
        }
    }
    // Idle glance: every 10 to 20 seconds the face turns to one side, a little up or down, for a moment. A new status
    // cancels it; the face and tilt of that status take over from wherever the glance was.
    LaunchedEffect(status, reduceMotion) {
        if (status != WalletStatus.Idle || reduceMotion) return@LaunchedEffect
        while (true) {
            delay(10_000L + random.nextLong(10_000))
            motion.glance(side = if (random.nextBoolean()) 1f else -1f, lift = if (random.nextBoolean()) 1f else -1f)
        }
    }
    // Waiting breathes slowly.
    val breath = if (motion.face == Face.Waiting && !reduceMotion) {
        rememberInfiniteTransition(label = "breath").animateFloat(1f, 1.04f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "breath").value
    } else {
        1f
    }
    // Idle floats: up 3 % and back down, slowly, easing in and out of the float so it never jumps.
    val floating by animateFloatAsState(
        if (status == WalletStatus.Idle && !reduceMotion) 1f else 0f,
        tween(FLOAT_MILLIS / 2, easing = EaseInOutSine),
        label = "floating",
    )
    val float = if (floating > 0f) {
        rememberInfiniteTransition(label = "float").animateFloat(0f, 1f, infiniteRepeatable(tween(FLOAT_MILLIS / 2, easing = EaseInOutSine), RepeatMode.Reverse), label = "float")
    } else {
        null
    }
    // Working: the flash ring goes out again and again while the bolt bobs.
    val pulse = if (status is WalletStatus.Working && !reduceMotion) {
        rememberInfiniteTransition(label = "pulse").animateFloat(0f, 1f, infiniteRepeatable(tween(PULSE_MILLIS, easing = EASE_OUT)), label = "pulse").value
    } else {
        null
    }

    Box(modifier.size(size)) {
        // The flash ring sits behind the bolt and doesn't move with it.
        Canvas(Modifier.fillMaxSize()) {
            val (ringScale, ringAlpha) = pulse?.let { lerp(0.7f, 1.35f, it) to lerp(0.8f, 0f, it) } ?: (motion.ringScale to motion.ringAlpha)
            if (ringAlpha <= 0f) return@Canvas
            val unit = this.size.minDimension / BOX
            drawCircle(
                color.copy(alpha = ringAlpha),
                radius = 50 * unit * ringScale,
                center = center,
                style = Stroke(width = 3 * unit),
            )
        }
        Canvas(
            Modifier.fillMaxSize().graphicsLayer {
                val boltHeight = this.size.minDimension * BOLT_HEIGHT / BOX
                // The bob: up 4 % and back, once per pulse.
                val bob = pulse?.let { 0.04f * sin(it * PI.toFloat()) } ?: 0f
                val drift = float?.let { FLOAT_HEIGHT * floating * it.value } ?: 0f
                translationY = (motion.ty - bob - drift) * boltHeight
                translationX = motion.shake * boltHeight
                scaleX = motion.sx * breath
                scaleY = motion.sy * breath
                rotationZ = motion.tilt
                alpha = motion.alpha
                // An offscreen layer, so the face can be cleared out of the bolt.
                compositingStrategy = CompositingStrategy.Offscreen
            },
        ) { drawMark(color, motion) }
    }
}

/** One pulse of the ring while the wallet works. */
private const val PULSE_MILLIS = 1_200

/** One float while idle, up and back down. */
private const val FLOAT_MILLIS = 4_000

/** How high the mark floats while idle, relative to the bolt's height. */
private const val FLOAT_HEIGHT = 0.03f

/** How long the mouth and the tilt follow the eyes when the mark glances. */
private const val GLANCE_LAG_MILLIS = 80L

/** How far the mouth moves with the eyes when the mark glances (half), and the head tilts toward them, in degrees. */
private const val GLANCE_MOUTH = 0.5f
private const val GLANCE_TILT = 2.5f

/** How long the mark stays happy after a payment arrived on the wallet tab. */
private const val HAPPY_FOR_MILLIS = 2_500L

/** The mark's box is -10..110: 120 units. */
private const val BOX = 120f

/** The bolt's height, stroke included: what translations are relative to (CSS `transform-box: fill-box`). */
private const val BOLT_HEIGHT = 100f

private val BOLT = listOf(62f to 6f, 16f to 58f, 44f to 58f, 34f to 94f, 84f to 38f, 57f to 38f, 70f to 6f)

/**
 * The bolt without its face (design/DESIGN.md: only below 24 dp, where a face can't be read), in [color], in a box of
 * [size].
 */
@Composable
internal fun ZapBolt(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / BOX
        translate(10 * unit, 10 * unit) { drawMarkBolt(color, unit) }
    }
}

/** The bolt, filled and stroked round: what the face is cut out of. */
private fun DrawScope.drawMarkBolt(color: Color, unit: Float) {
    val bolt = Path().apply {
        BOLT.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * unit, y * unit) else lineTo(x * unit, y * unit) }
        close()
    }
    drawPath(bolt, color)
    drawPath(bolt, color, style = Stroke(width = 12 * unit, join = StrokeJoin.Round))
}

private fun DrawScope.drawMark(color: Color, motion: MarkMotion) {
    val unit = size.minDimension / BOX
    translate(10 * unit, 10 * unit) {
        drawMarkBolt(color, unit)

        // The face, cut out: whatever is behind the mark shows through.
        val line = Stroke(width = 3.6f * unit, cap = StrokeCap.Round)
        val eyes = listOf(Offset(41f, 47f), Offset(58f, 45f)).map { it + motion.look }
        when {
            motion.happyEyes -> listOf(Offset(36.5f, 48.5f), Offset(53.5f, 46.5f)).forEach { (x, y) ->
                val arc = Path().apply {
                    moveTo(x * unit, y * unit)
                    quadraticTo((x + 4.5f) * unit, (y - 5.5f) * unit, (x + 9f) * unit, y * unit)
                }
                drawPath(arc, Color.Black, style = line, blendMode = BlendMode.Clear)
            }
            motion.blink -> eyes.forEach { (x, y) ->
                drawLine(Color.Black, Offset((x - 3.4f) * unit, y * unit), Offset((x + 3.4f) * unit, y * unit), 2.6f * unit, StrokeCap.Round, blendMode = BlendMode.Clear)
            }
            else -> eyes.forEach { (x, y) -> drawCircle(Color.Black, 3.8f * unit, Offset(x * unit, y * unit), blendMode = BlendMode.Clear) }
        }
        val m = motion.mouth
        val mouth = Path().apply {
            moveTo(m[0] * unit, m[1] * unit)
            quadraticTo(m[2] * unit, m[3] * unit, m[4] * unit, m[5] * unit)
        }
        drawPath(mouth, Color.Black, style = line, blendMode = BlendMode.Clear)
    }
}

/** A face: its eyes and its mouth (a quadratic curve `x0 y0 cx cy x1 y1`, so faces morph into each other). */
internal enum class Face(val mouth: FloatArray, val look: Offset = Offset.Zero, val happyEyes: Boolean = false) {
    Rest(floatArrayOf(44f, 55.5f, 51f, 61.5f, 58f, 53.5f)),
    Curious(floatArrayOf(47.5f, 56.5f, 51f, 59f, 54.5f, 56f)),
    Waiting(floatArrayOf(46f, 56f, 51f, 58.5f, 56f, 55.5f), look = Offset(2f, -1.5f)),
    Focus(floatArrayOf(46f, 56f, 51f, 58.5f, 56f, 55.5f)),
    Happy(floatArrayOf(42.5f, 54f, 51f, 66f, 60f, 52f), happyEyes = true),
    Oops(floatArrayOf(45f, 59f, 51f, 54f, 57f, 58f)),
}

private val EASE_OUT = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val EASE_IN = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val DROP = CubicBezierEasing(0.3f, 1.4f, 0.5f, 1f)
private val RISE = CubicBezierEasing(0.5f, 0f, 0.7f, 0.4f)

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

/**
 * The mark's moving parts, and the motions of DESIGN.md that drive them; the first status without its motion with [settleNext]; the
 * random moments drawn from [random].
 */
private class MarkMotion(private var settleNext: Boolean, private val random: Random) {
    var reduceMotion = false

    /** On a success screen: a payment that went out ends happy, not calm. */
    var celebrate = false
    var onArrived: () -> Unit = {}

    var face by mutableStateOf(Face.Rest)
    var mouth by mutableStateOf(Face.Rest.mouth)
    var look by mutableStateOf(Offset.Zero)
    var happyEyes by mutableStateOf(false)
    var blink by mutableStateOf(false)
    var ty by mutableFloatStateOf(0f)
    var sx by mutableFloatStateOf(1f)
    var sy by mutableFloatStateOf(1f)
    var alpha by mutableFloatStateOf(1f)
    var tilt by mutableFloatStateOf(0f)
    var shake by mutableFloatStateOf(0f)
    var ringScale by mutableFloatStateOf(1f)
    var ringAlpha by mutableFloatStateOf(0f)

    /** Settles on the face for [status], with the motion that leads there. */
    suspend fun show(status: WalletStatus) {
        if (settleNext) {
            settleNext = false
            return settle(status)
        }
        if (status !is WalletStatus.Empty) untilt()
        when (status) {
            is WalletStatus.PaymentReceived -> receive()
            is WalletStatus.Sent -> {
                send()
                if (celebrate) face(Face.Happy, 220)
            }
            // Something the user did worked (a mint, an address, an account added, a scan finished).
            is WalletStatus.Done -> face(Face.Happy, 220)
            is WalletStatus.Problem -> oops()
            WalletStatus.Empty -> curious()
            WalletStatus.AwaitingPayment, WalletStatus.WaitingForRecipient -> face(Face.Waiting, 220)
            WalletStatus.Sending, is WalletStatus.Working -> face(Face.Focus, 200)
            else -> face(Face.Rest, 220)
        }
    }

    /** Shows the face for [status] at once, as its motion would end. */
    private suspend fun settle(status: WalletStatus) {
        val reduce = reduceMotion
        reduceMotion = true
        try {
            show(status)
        } finally {
            reduceMotion = reduce
        }
    }

    /** Morphs to [to] over [millis]: the mouth tweens (ease-out cubic), the eyes switch halfway. */
    suspend fun face(to: Face, millis: Int) {
        val fromMouth = mouth
        val fromLook = look
        face = to
        if (reduceMotion || millis == 0) {
            mouth = to.mouth; look = to.look; happyEyes = to.happyEyes
            return
        }
        animate(0f, 1f, animationSpec = tween(millis, easing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f))) { t, _ ->
            mouth = FloatArray(6) { lerp(fromMouth[it], to.mouth[it], t) }
            look = Offset(lerp(fromLook.x, to.look.x, t), lerp(fromLook.y, to.look.y, t))
            if (t >= 0.5f) happyEyes = to.happyEyes
        }
    }

    suspend fun blink() {
        blink = true
        delay(130)
        blink = false
    }

    /**
     * Glance: the face turns to one side ([side] -1 left, 1 right), a little down or up ([lift] 1 or -1), stays a
     * moment and comes back; only at Rest. The eyes lead, the mouth and a slight head tilt follow, as a head turns.
     */
    suspend fun glance(side: Float, lift: Float) {
        if (face != Face.Rest) return
        val eyes = Offset(2.5f * side, lift)
        turn(0f, 1f, eyes, side, millis = 240 + random.nextInt(100))
        delay(700L + random.nextLong(600))
        turn(1f, 0f, eyes, side, millis = 280 + random.nextInt(100))
    }

    /** One way of a glance, from [from] to [to] of the way there: the eyes, then the mouth and the tilt after them. */
    private suspend fun turn(from: Float, to: Float, eyes: Offset, side: Float, millis: Int) = coroutineScope {
        launch {
            animate(from, to, animationSpec = tween(millis, easing = EASE_OUT)) { t, _ ->
                // Another face takes the eyes over (a payment arrived): from then on the glance leaves them alone.
                if (face == Face.Rest) look = eyes * t
            }
        }
        delay(GLANCE_LAG_MILLIS)
        val mouthMoves = eyes.x * GLANCE_MOUTH to eyes.y * GLANCE_MOUTH / 2
        animate(from, to, animationSpec = tween(millis, easing = EASE_OUT)) { t, _ ->
            if (face == Face.Rest) mouth = FloatArray(6) { Face.Rest.mouth[it] + t * if (it % 2 == 0) mouthMoves.first else mouthMoves.second }
            tilt = GLANCE_TILT * side * t
        }
    }

    private fun rest() {
        ty = 0f; sx = 1f; sy = 1f; alpha = 1f; shake = 0f; ringAlpha = 0f
    }

    /** Receive: the bolt drops in from above and squashes, a flash ring goes out, then the face lights up. */
    suspend fun receive() {
        if (reduceMotion) {
            rest(); face(Face.Happy, 0); onArrived(); return
        }
        coroutineScope {
            ty = -0.7f; alpha = 0f
            launch {
                animate(0f, 1f, animationSpec = tween(700, easing = EASE_OUT)) { v, _ ->
                    ringScale = lerp(0.7f, 1.35f, v); ringAlpha = lerp(0.8f, 0f, v)
                }
            }
            animate(0f, 1f, animationSpec = tween(650, easing = DROP)) { v, _ ->
                if (v < 0.6f) {
                    val k = v / 0.6f
                    ty = lerp(-0.7f, 0.06f, k); sx = lerp(1f, 1.08f, k); sy = lerp(1f, 0.9f, k); alpha = k.coerceIn(0f, 1f)
                } else {
                    val k = (v - 0.6f) / 0.4f
                    ty = lerp(0.06f, 0f, k); sx = lerp(1.08f, 1f, k); sy = lerp(0.9f, 1f, k); alpha = 1f
                }
            }
        }
        rest()
        onArrived()
        face(Face.Happy, 220)
    }

    /** Send is receive backwards: focus, the ring pulls in, the bolt squashes and rises out, then fades back calmly. */
    suspend fun send() {
        if (reduceMotion) {
            rest(); face(Face.Rest, 0); return
        }
        face(Face.Focus, 200)
        coroutineScope {
            launch {
                animate(0f, 1f, animationSpec = tween(480, easing = EASE_IN)) { v, _ ->
                    if (v < 0.8f) {
                        ringScale = lerp(1.35f, 0.75f, v / 0.8f); ringAlpha = 0.8f
                    } else {
                        val k = (v - 0.8f) / 0.2f
                        ringScale = lerp(0.75f, 0.7f, k); ringAlpha = lerp(0.8f, 0f, k)
                    }
                }
            }
            delay(260)
            animate(0f, 1f, animationSpec = tween(650, easing = RISE)) { v, _ ->
                if (v < 0.35f) {
                    val k = v / 0.35f
                    ty = lerp(0f, 0.06f, k); sx = lerp(1f, 1.08f, k); sy = lerp(1f, 0.9f, k)
                } else {
                    val k = (v - 0.35f) / 0.65f
                    ty = lerp(0.06f, -0.7f, k); sx = lerp(1.08f, 1f, k); sy = lerp(0.9f, 1f, k); alpha = lerp(1f, 0f, k)
                }
            }
        }
        delay(220)
        ty = 0f; ringAlpha = 0f
        face(Face.Rest, 0)
        animate(0f, 1f, animationSpec = tween(420, easing = EASE_OUT)) { v, _ ->
            alpha = v; sx = lerp(0.94f, 1f, v); sy = sx
        }
        rest()
    }

    /** Oops: the face worries, then shakes once. */
    suspend fun oops() {
        rest()
        face(Face.Oops, 200)
        if (reduceMotion) return
        animate(
            0f, 0f,
            animationSpec = keyframes {
                durationMillis = 420
                -0.06f at 105
                0.06f at 210
                -0.04f at 315
            },
        ) { v, _ -> shake = v }
        shake = 0f
    }

    /** Empty: the head tilts and the smile gets small. */
    suspend fun curious() = coroutineScope {
        rest()
        launch { face(Face.Curious, 400) }
        if (reduceMotion) tilt = -9f else animate(tilt, -9f, animationSpec = tween(400, easing = EASE_OUT)) { v, _ -> tilt = v }
    }

    private suspend fun untilt() {
        if (tilt == 0f) return
        if (reduceMotion) tilt = 0f else animate(tilt, 0f, animationSpec = tween(300, easing = EASE_OUT)) { v, _ -> tilt = v }
    }
}
