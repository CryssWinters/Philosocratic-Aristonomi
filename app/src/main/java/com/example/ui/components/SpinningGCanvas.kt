package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.IronGallInk

/**
 * Rotating Yin-Yang emblem rendered in gold and dark ink via Canvas vectors.
 * Scales cleanly to any container size and accelerates smoothly while thinking.
 */
@Composable
fun SpinningGCanvas(
  modifier: Modifier = Modifier,
  isThinking: Boolean = false,
  primaryColor: Color = AmberGold,
  accentColor: Color = EmpiricalCyan,
  darkInkColor: Color = IronGallInk
) {
  val infiniteTransition = rememberInfiniteTransition(label = "SpinningYinYang")
  val rotationAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(if (isThinking) 2200 else 6000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "Rotation"
  )

  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(2200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "Pulse"
  )

  Canvas(
    modifier = modifier
      .fillMaxSize()
      .testTag("spinning_g_canvas")
  ) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = (size.minDimension / 2.45f) * pulseScale
    val halfRadius = radius / 2f
    val dotRadius = radius * 0.16f

    // Subtle outer hairline harmonic ring
    drawCircle(
      color = accentColor.copy(alpha = 0.25f),
      radius = radius * 1.16f,
      center = Offset(cx, cy),
      style = Stroke(width = 1.4f)
    )

    rotate(degrees = rotationAngle, pivot = Offset(cx, cy)) {
      // Base dark-ink disc
      drawCircle(
        color = darkInkColor,
        radius = radius,
        center = Offset(cx, cy)
      )

      // Gold S-curve half constructed from main right semicircle + top gold lobe + bottom dark cut
      val goldPath = Path().apply {
        addArc(
          oval = Rect(
            offset = Offset(cx - radius, cy - radius),
            size = Size(radius * 2f, radius * 2f)
          ),
          startAngleDegrees = -90f,
          sweepAngleDegrees = 180f
        )
        arcTo(
          rect = Rect(
            offset = Offset(cx - halfRadius, cy),
            size = Size(radius, radius)
          ),
          startAngleDegrees = 90f,
          sweepAngleDegrees = 180f,
          forceMoveTo = false
        )
        arcTo(
          rect = Rect(
            offset = Offset(cx - halfRadius, cy - radius),
            size = Size(radius, radius)
          ),
          startAngleDegrees = 90f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false
        )
        close()
      }

      drawPath(
        path = goldPath,
        color = primaryColor
      )

      // Ensure crisp circular lobes with zero anti-aliasing seam
      drawCircle(
        color = primaryColor,
        radius = halfRadius,
        center = Offset(cx, cy - halfRadius)
      )
      drawCircle(
        color = darkInkColor,
        radius = halfRadius,
        center = Offset(cx, cy + halfRadius)
      )

      // Reciprocal eye dots
      drawCircle(
        color = darkInkColor,
        radius = dotRadius,
        center = Offset(cx, cy - halfRadius)
      )
      drawCircle(
        color = primaryColor,
        radius = dotRadius,
        center = Offset(cx, cy + halfRadius)
      )

      // Fine gold outer rim so the dark half remains legible on obsidian backgrounds
      drawCircle(
        color = primaryColor.copy(alpha = 0.85f),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = (radius * 0.055f).coerceAtLeast(1.2f))
      )
    }
  }
}
