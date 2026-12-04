package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.data.preferences.KrackleIntensity
import com.example.ui.theme.ShiftLogThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val BURST_DURATION_NS = 540_000_000L // 540ms crisp cosmic burst

internal data class KrackleDotSpec(
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusPx: Float,
    val phaseOffset: Float,
    val isSecondary: Boolean,
)

internal data class KrackleBurst(
    val id: Long,
    val origin: Offset,
    val startNanos: Long,
    val scale: Float,
    val dots: List<KrackleDotSpec>,
    val arcAngles: List<Float>,
)

@Stable
class KirbyKrackleController {
    internal val bursts = mutableStateListOf<KrackleBurst>()
    internal var hostSize: IntSize = IntSize.Zero
    private var nextId = 1L

    fun triggerBurst(
        origin: Offset,
        scale: Float = 1f,
        subtle: Boolean = false,
    ) {
        val now = System.nanoTime()
        val id = nextId++
        val seed = (id * 2654435761L) xor now
        val dotCount = if (subtle) 8 else 14
        val dots = List(dotCount) { i ->
            val h1 = hashFloat(seed + i * 31L)
            val h2 = hashFloat(seed + i * 73L + 17L)
            val h3 = hashFloat(seed + i * 127L + 53L)
            val baseAngle = (i.toFloat() / dotCount.toFloat()) * (2f * PI.toFloat())
            val jitterAngle = (h1 - 0.5f) * 0.42f
            KrackleDotSpec(
                angleRad = baseAngle + jitterAngle,
                distanceFactor = 0.42f + h2 * 0.68f,
                radiusPx = (4.2f + h3 * 7.8f) * scale,
                phaseOffset = h1 * 0.25f,
                isSecondary = i % 4 == 0,
            )
        }
        val arcCount = if (subtle) 2 else 4
        val arcAngles = List(arcCount) { i ->
            (i.toFloat() / arcCount.toFloat()) * (2f * PI.toFloat()) + hashFloat(seed + i * 97L) * 0.8f
        }
        // Cap simultaneous bursts for rock-solid 120fps performance
        if (bursts.size >= 6) {
            bursts.removeAt(0)
        }
        bursts.add(
            KrackleBurst(
                id = id,
                origin = origin,
                startNanos = now,
                scale = scale,
                dots = dots,
                arcAngles = arcAngles,
            )
        )
    }

    fun triggerCenterSurge() {
        val w = hostSize.width.toFloat().coerceAtLeast(100f)
        val h = hostSize.height.toFloat().coerceAtLeast(100f)
        triggerBurst(origin = Offset(w * 0.5f, h * 0.42f), scale = 1.45f, subtle = false)
    }

    private fun hashFloat(v: Long): Float {
        var x = v
        x = x xor (x ushr 16)
        x *= 0x7feb352dL
        x = x xor (x ushr 15)
        x *= 0x846ca68bL
        x = x xor (x ushr 16)
        return ((x and 0xFFFFL).toFloat() / 65535f)
    }
}

val LocalKirbyKrackleController = compositionLocalOf<KirbyKrackleController?> { null }

/**
 * Root non-blocking Doctor Doom-inspired Kirby Krackle interactive energy host.
 *
 * Observes pointer-down taps via [PointerEventPass.Initial] WITHOUT consuming events so
 * scrolling, clicks, ripples, and text fields behave 100% natively while every touch emits
 * authentic cosmic Kirby Krackle negative-space black orbs ringed by crackling plasma halos.
 */
@Composable
fun KirbyKrackleInteractiveHost(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val intensity = c.krackleIntensity
    val controller = remember { KirbyKrackleController() }
    var frameNanos by remember { mutableLongStateOf(0L) }

    // Frame clock runs ONLY while bursts are active -> zero idle battery/GPU overhead
    LaunchedEffect(controller.bursts.size) {
        while (controller.bursts.isNotEmpty()) {
            val now = withFrameNanos { it }
            frameNanos = now
            controller.bursts.removeAll { (now - it.startNanos) >= BURST_DURATION_NS }
        }
    }

    CompositionLocalProvider(LocalKirbyKrackleController provides controller) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onSizeChanged { controller.hostSize = it }
                .pointerInput(intensity) {
                    if (intensity == KrackleIntensity.OFF) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial,
                        )
                        controller.triggerBurst(
                            origin = down.position,
                            scale = if (intensity == KrackleIntensity.SUBTLE) 0.78f else 1.0f,
                            subtle = intensity == KrackleIntensity.SUBTLE,
                        )
                    }
                },
        ) {
            content()

            // Floating cosmic Kirby Krackle particle & electrostatic arc layer
            if (intensity != KrackleIntensity.OFF && controller.bursts.isNotEmpty()) {
                val primaryAura = c.krackleAura
                val secondaryAura = c.krackleSecondaryAura
                val coreInk = c.krackleCore
                val alphaBoost = if (intensity == KrackleIntensity.SUBTLE) 0.62f else 0.94f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Read frameNanos to ensure continuous redraw while active
                    val now = if (frameNanos == 0L) System.nanoTime() else frameNanos

                    controller.bursts.forEach { burst ->
                        val rawT = ((now - burst.startNanos).toFloat() / BURST_DURATION_NS.toFloat()).coerceIn(0f, 1f)
                        val easeOut = 1f - (1f - rawT).pow(3f)
                        val fade = (1f - rawT).pow(1.4f) * alphaBoost
                        if (fade <= 0.01f) return@forEach

                        val maxReach = 92f * burst.scale

                        // 1. Expanding arcane energy shockwave ring
                        val ringRadius = (14f + easeOut * maxReach * 0.92f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    primaryAura.copy(alpha = fade * 0.34f),
                                    Color.Transparent,
                                ),
                                center = burst.origin,
                                radius = ringRadius + 18f,
                            ),
                            center = burst.origin,
                            radius = ringRadius + 18f,
                        )
                        drawCircle(
                            color = primaryAura.copy(alpha = fade * 0.52f),
                            radius = ringRadius,
                            center = burst.origin,
                            style = Stroke(width = (2.2f * (1f - rawT * 0.6f)).coerceAtLeast(0.6f)),
                        )

                        // 2. Jagged electrostatic Doctor Doom micro-arcs during initial surge
                        if (rawT < 0.58f) {
                            val arcFade = ((0.58f - rawT) / 0.58f) * fade
                            burst.arcAngles.forEachIndexed { idx, angle ->
                                val arcLen = maxReach * (0.45f + easeOut * 0.45f)
                                val midAngle = angle + if (idx % 2 == 0) 0.19f else -0.19f
                                val p0 = burst.origin
                                val p1 = Offset(
                                    burst.origin.x + cos(midAngle) * (arcLen * 0.48f),
                                    burst.origin.y + sin(midAngle) * (arcLen * 0.48f),
                                )
                                val p2 = Offset(
                                    burst.origin.x + cos(angle - 0.09f) * (arcLen * 0.78f),
                                    burst.origin.y + sin(angle - 0.09f) * (arcLen * 0.78f),
                                )
                                val p3 = Offset(
                                    burst.origin.x + cos(angle) * arcLen,
                                    burst.origin.y + sin(angle) * arcLen,
                                )
                                val path = Path().apply {
                                    moveTo(p0.x, p0.y)
                                    lineTo(p1.x, p1.y)
                                    lineTo(p2.x, p2.y)
                                    lineTo(p3.x, p3.y)
                                }
                                drawPath(
                                    path = path,
                                    color = primaryAura.copy(alpha = arcFade * 0.78f),
                                    style = Stroke(
                                        width = 2.0f,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                    ),
                                )
                            }
                        }

                        // 3. Authentic Jack Kirby Krackle clusters: glowing plasma corona + solid jet-black core orb
                        burst.dots.forEach { dot ->
                            val dist = (10f + easeOut * maxReach * dot.distanceFactor)
                            val cx = burst.origin.x + cos(dot.angleRad) * dist
                            val cy = burst.origin.y + sin(dot.angleRad) * dist
                            val center = Offset(cx, cy)
                            val sizeCurve = sin((rawT * PI).toFloat()).coerceIn(0f, 1f)
                            val r = dot.radiusPx * (0.45f + sizeCurve * 0.75f)
                            val auraColor = if (dot.isSecondary) secondaryAura else primaryAura

                            drawKirbyKrackleOrb(
                                center = center,
                                coreRadius = r,
                                coreColor = coreInk.copy(alpha = (fade * 1.15f).coerceIn(0f, 1f)),
                                auraColor = auraColor.copy(alpha = fade * 0.92f),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws a single iconic Jack Kirby Krackle sphere: radial glowing plasma halo surrounding
 * a crisp negative-space obsidian-black ink core with an inner electric rim highlight.
 */
internal fun DrawScope.drawKirbyKrackleOrb(
    center: Offset,
    coreRadius: Float,
    coreColor: Color,
    auraColor: Color,
) {
    if (coreRadius <= 0.4f) return
    val haloRadius = coreRadius * 2.45f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                auraColor,
                auraColor.copy(alpha = auraColor.alpha * 0.42f),
                Color.Transparent,
            ),
            center = center,
            radius = haloRadius,
        ),
        center = center,
        radius = haloRadius,
    )
    drawCircle(
        color = coreColor,
        radius = coreRadius,
        center = center,
    )
    drawCircle(
        color = auraColor.copy(alpha = (auraColor.alpha * 0.85f).coerceIn(0f, 1f)),
        radius = coreRadius * 1.08f,
        center = center,
        style = Stroke(width = (coreRadius * 0.24f).coerceIn(0.8f, 2.2f)),
    )
}

/**
 * Subtle continuous Kirby Krackle ambient edge energy field placed along the perimeter corners
 * of Hero Panels and Splash Screens. Keeps the center completely clear for typography while
 * infusing Doctor Doom's unmistakable crackling cosmic power into the Liquid Glass frame.
 */
@Composable
fun KirbyKrackleEdgeField(
    modifier: Modifier = Modifier,
    intensityMultiplier: Float = 1f,
) {
    val c = ShiftLogThemeTokens.colors
    if (c.krackleIntensity == KrackleIntensity.OFF) return

    val modeScale = if (c.krackleIntensity == KrackleIntensity.SUBTLE) 0.55f else 1f
    val transition = rememberInfiniteTransition(label = "kirby_edge_field")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "kirby_edge_phase",
    )

    val primary = c.krackleAura
    val secondary = c.krackleSecondaryAura
    val core = c.krackleCore

    Canvas(modifier = modifier) {
        val alphaBase = (0.72f * modeScale * intensityMultiplier).coerceIn(0f, 1f)

        // Top-right cosmic cluster
        val trBase = Offset(size.width * 0.90f, size.height * 0.16f)
        val trSpecs = listOf(
            Triple(0f, 0f, 5.4f),
            Triple(-16f, 11f, 3.6f),
            Triple(11f, 16f, 4.1f),
            Triple(-24f, -6f, 2.8f),
            Triple(6f, -15f, 3.0f),
            Triple(-8f, 25f, 2.4f),
        )
        trSpecs.forEachIndexed { idx, (dx, dy, r) ->
            val driftX = cos(phase + idx * 1.15f) * 4.5f
            val driftY = sin(phase * 1.1f + idx * 0.9f) * 4.5f
            val pulse = 0.84f + 0.16f * sin(phase * 2f + idx * 1.4f)
            drawKirbyKrackleOrb(
                center = Offset(trBase.x + dx + driftX, trBase.y + dy + driftY),
                coreRadius = r * pulse * modeScale,
                coreColor = core.copy(alpha = alphaBase),
                auraColor = (if (idx % 3 == 0) secondary else primary).copy(alpha = alphaBase * 0.85f),
            )
        }

        // Bottom-left cosmic cluster
        val blBase = Offset(size.width * 0.08f, size.height * 0.88f)
        val blSpecs = listOf(
            Triple(0f, 0f, 4.8f),
            Triple(16f, -8f, 3.4f),
            Triple(-10f, -15f, 3.1f),
            Triple(25f, 5f, 2.6f),
            Triple(7f, 12f, 2.2f),
        )
        blSpecs.forEachIndexed { idx, (dx, dy, r) ->
            val driftX = sin(phase + idx * 1.25f) * 4.0f
            val driftY = cos(phase * 0.9f + idx * 1.05f) * 4.0f
            val pulse = 0.85f + 0.15f * cos(phase * 2f + idx)
            drawKirbyKrackleOrb(
                center = Offset(blBase.x + dx + driftX, blBase.y + dy + driftY),
                coreRadius = r * pulse * modeScale,
                coreColor = core.copy(alpha = alphaBase),
                auraColor = (if (idx == 1) secondary else primary).copy(alpha = alphaBase * 0.82f),
            )
        }
    }
}

/**
 * Compact animated Kirby Krackle halo rendered behind the primary Floating Action Button
 * so primary actions pulse subtly with Doctor Doom's arcane energy.
 */
@Composable
fun KirbyKrackleFabHalo(
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    if (c.krackleIntensity == KrackleIntensity.OFF) return

    val transition = rememberInfiniteTransition(label = "fab_krackle_halo")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fab_krackle_phase",
    )
    val scale = if (c.krackleIntensity == KrackleIntensity.SUBTLE) 0.65f else 1f
    val primary = c.krackleAura
    val secondary = c.krackleSecondaryAura
    val core = c.krackleCore

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val orbitR = (size.minDimension / 2f) * 0.86f
        val count = 6
        for (i in 0 until count) {
            val angle = phase + (i * (2f * PI.toFloat() / count))
            val r = (if (i % 2 == 0) 3.4f else 2.4f) * scale
            val pos = Offset(
                center.x + cos(angle) * orbitR,
                center.y + sin(angle) * orbitR,
            )
            drawKirbyKrackleOrb(
                center = pos,
                coreRadius = r,
                coreColor = core.copy(alpha = 0.85f * scale),
                auraColor = (if (i == 0 || i == 3) secondary else primary).copy(alpha = 0.85f * scale),
            )
        }
    }
}
