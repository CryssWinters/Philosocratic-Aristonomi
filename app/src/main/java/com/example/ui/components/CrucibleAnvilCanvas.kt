package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.crucible.ForgeDomain
import com.example.data.crucible.ForgeScar
import com.example.data.crucible.MAX_FORGE_RATE_PERCENT
import com.example.data.crucible.MAX_FORGE_TEMP_C
import com.example.data.crucible.MIN_FORGE_TEMP_C
import com.example.data.crucible.thermalColorForTemp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom living-anvil canvas:
 * - Blackened hammered iron base with radial ember core scaled by live forge temperature
 * - Heat-lines across the face reflecting rate tension (0%–10%)
 * - Glowing allocation veins colored by accumulated domain totals
 * - Permanent etched scar notches burned into the rim for every irreversible forging
 * - Molten spark burst on every new strike
 */
@Composable
fun CrucibleAnvilCanvas(
  temperatureC: Int,
  ratePercent: Double,
  activeCardCount: Int,
  domainVeinTotals: Map<String, Double>,
  scarCount: Int,
  lastStrikeEvent: Pair<Long, ForgeScar>?,
  modifier: Modifier = Modifier
) {
  val emberColor = thermalColorForTemp(temperatureC)
  val tempFraction = ((temperatureC - MIN_FORGE_TEMP_C).toFloat() /
    (MAX_FORGE_TEMP_C - MIN_FORGE_TEMP_C).coerceAtLeast(1)).coerceIn(0f, 1f)
  val rateFraction = (ratePercent.toFloat() / MAX_FORGE_RATE_PERCENT.toFloat()).coerceIn(0f, 1f)

  val infinite = rememberInfiniteTransition(label = "anvil_pulse")
  val pulse by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(
        durationMillis = (2600 - (tempFraction * 1200).toInt()).coerceAtLeast(1100),
        easing = FastOutSlowInEasing
      ),
      repeatMode = RepeatMode.Reverse
    ),
    label = "ember_breath"
  )
  val shimmer by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 4800, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "vein_shimmer"
  )

  val strikeBurst = remember { Animatable(0f) }
  LaunchedEffect(lastStrikeEvent?.first) {
    if (lastStrikeEvent != null) {
      strikeBurst.snapTo(1f)
      strikeBurst.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
      )
    }
  }

  val topVeins = remember(domainVeinTotals) {
    domainVeinTotals.entries
      .sortedByDescending { abs(it.value) }
      .take(5)
      .mapNotNull { entry ->
        val domain = ForgeDomain.entries.firstOrNull { it.name == entry.key }
        if (domain != null) domain to entry.value else null
      }
  }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val baseRadius = min(w, h) * 0.46f

    // 1. Blackened forged-iron background slab
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFF141110),
          Color(0xFF0A0909),
          Color(0xFF040405)
        ),
        center = Offset(cx, cy),
        radius = w.coerceAtLeast(h) * 0.72f
      )
    )

    // 2. Ember core glow — breathes faster and brighter with temperature & loaded shards
    val shardBoost = (activeCardCount / 12f) * 0.22f
    val burstBoost = strikeBurst.value * 0.5f
    val coreAlpha = (0.16f + tempFraction * 0.28f + pulse * 0.1f + shardBoost + burstBoost)
      .coerceIn(0f, 0.85f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          emberColor.copy(alpha = coreAlpha),
          emberColor.copy(alpha = coreAlpha * 0.35f),
          Color.Transparent
        ),
        center = Offset(cx, cy),
        radius = baseRadius * (1.18f + pulse * 0.12f + strikeBurst.value * 0.35f)
      ),
      radius = baseRadius * 1.6f,
      center = Offset(cx, cy)
    )

    // 3. Heat-lines across the blackened metal (count & intensity rise with rate tension)
    val lineCount = (4 + (rateFraction * 6).toInt()).coerceIn(4, 10)
    for (i in 0 until lineCount) {
      val frac = (i + 0.5f) / lineCount
      val yStart = h * (0.1f + frac * 0.8f)
      val tilt = (if (i % 2 == 0) 1f else -1f) * (14f + rateFraction * 18f)
      val phase = (shimmer + i * 0.19f) % 1f
      val lineAlpha = (0.08f + rateFraction * 0.22f + sin(phase * PI).toFloat() * 0.14f)
        .coerceIn(0f, 0.55f)
      val path = Path().apply {
        moveTo(0f, yStart)
        cubicTo(
          w * 0.28f, yStart - tilt * 0.6f,
          w * 0.68f, yStart + tilt * 0.7f,
          w, yStart - tilt * 0.2f
        )
      }
      drawPath(
        path = path,
        color = emberColor.copy(alpha = lineAlpha),
        style = Stroke(width = 1.2.dp.toPx() + (rateFraction * 1.0f), cap = StrokeCap.Round)
      )
    }

    // 4. Glowing fund-allocation veins radiating from the core
    topVeins.forEachIndexed { idx, (domain, value) ->
      val angle = ((idx * (360f / topVeins.size.coerceAtLeast(1))) - 90f) * (PI / 180.0)
      val reach = baseRadius * (0.9f + (abs(value).toFloat() / 80f).coerceIn(0.1f, 0.75f))
      val endX = cx + (cos(angle) * reach * 1.35).toFloat()
      val endY = cy + (sin(angle) * reach * 0.82).toFloat()
      val midX = (cx + endX) / 2f + (sin(angle) * 16f).toFloat()
      val midY = (cy + endY) / 2f - (cos(angle) * 12f).toFloat()
      val veinPath = Path().apply {
        moveTo(cx, cy)
        quadraticTo(midX, midY, endX, endY)
      }
      val veinAlpha = (0.35f + 0.25f * pulse + strikeBurst.value * 0.35f).coerceIn(0f, 0.9f)
      drawPath(
        path = veinPath,
        color = domain.veinColor.copy(alpha = veinAlpha),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
      )
      drawCircle(
        color = domain.veinColor.copy(alpha = veinAlpha),
        radius = 3.2.dp.toPx(),
        center = Offset(endX, endY)
      )
    }

    // 5. Outer forged anvil ring
    drawCircle(
      color = emberColor.copy(alpha = 0.22f + pulse * 0.14f),
      radius = baseRadius * 0.96f,
      center = Offset(cx, cy),
      style = Stroke(width = 1.5.dp.toPx())
    )

    // 6. Active shard charge ticks inside ring (12 sockets around the perimeter)
    val socketRadius = baseRadius * 0.84f
    for (s in 0 until 12) {
      val a = ((s * 30f) - 90f) * (PI / 180.0)
      val sx = cx + (cos(a) * socketRadius).toFloat()
      val sy = cy + (sin(a) * socketRadius).toFloat()
      val filled = s < activeCardCount
      drawCircle(
        color = if (filled) emberColor else Color(0xFF2B2724),
        radius = if (filled) 3.8.dp.toPx() else 2.dp.toPx(),
        center = Offset(sx, sy)
      )
    }

    // 7. Permanent etched scar notches along the far outer rim (up to 48 visible)
    val visibleScars = scarCount.coerceAtMost(48)
    val scarInner = baseRadius * 1.03f
    val scarOuter = baseRadius * 1.13f
    for (k in 0 until visibleScars) {
      val angle = ((k * (360f / 48f)) - 90f) * (PI / 180.0)
      val start = Offset(
        cx + (cos(angle) * scarInner).toFloat(),
        cy + (sin(angle) * scarInner).toFloat()
      )
      val end = Offset(
        cx + (cos(angle) * scarOuter).toFloat(),
        cy + (sin(angle) * scarOuter).toFloat()
      )
      drawLine(
        color = emberColor.copy(alpha = 0.72f),
        start = start,
        end = end,
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round
      )
    }

    // 8. Molten spark burst on strike
    if (strikeBurst.value > 0.01f) {
      val progress = 1f - strikeBurst.value
      val sparkColor = lastStrikeEvent?.second?.verdict?.color ?: emberColor
      val sparkCount = 18
      for (sp in 0 until sparkCount) {
        val a = ((sp * (360f / sparkCount)) + progress * 28f) * (PI / 180.0)
        val dist = baseRadius * (0.25f + progress * 1.45f)
        val pos = Offset(
          cx + (cos(a) * dist).toFloat(),
          cy + (sin(a) * dist).toFloat()
        )
        drawCircle(
          color = sparkColor.copy(alpha = strikeBurst.value * 0.9f),
          radius = (3.4.dp.toPx() * strikeBurst.value).coerceAtLeast(1f),
          center = pos
        )
      }
      drawCircle(
        color = sparkColor.copy(alpha = strikeBurst.value * 0.65f),
        radius = baseRadius * (0.4f + progress * 1.1f),
        center = Offset(cx, cy),
        style = Stroke(width = 2.5.dp.toPx() * strikeBurst.value)
      )
    }
  }
}
