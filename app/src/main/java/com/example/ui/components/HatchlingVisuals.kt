package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.crucible.HatchedMythEgg
import com.example.data.crucible.HatchlingCompanion
import com.example.data.crucible.HatchlingStage
import com.example.data.crucible.MythEggTier
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen

private fun hatchlingBodyColor(tier: MythEggTier): Color = when (tier) {
  MythEggTier.SOLAR_MYTHIC -> EmpiricalCyan
  MythEggTier.GILDED_FABLE -> AmberGold
  MythEggTier.EMBER_RELIC -> SurplusGreen
  MythEggTier.ASH_BOUND -> MutedSlate
  MythEggTier.CRACKED_HOLLOW -> DeficitRed
}

private fun hatchlingCrestColor(tier: MythEggTier): Color = when (tier) {
  MythEggTier.SOLAR_MYTHIC -> AmberGold
  MythEggTier.GILDED_FABLE -> SurplusGreen
  MythEggTier.EMBER_RELIC -> AmberGold
  MythEggTier.ASH_BOUND -> Color(0xFFD97736)
  MythEggTier.CRACKED_HOLLOW -> Color(0xFF4B4747)
}

/**
 * Original cream spotted Myth Egg visual with bold tier-colored spots and optional crack lines.
 */
@Composable
fun SpottedMythEggGlyph(
  spotColor: Color,
  crackLevel: Int,
  modifier: Modifier = Modifier
) {
  Canvas(
    modifier = modifier.semantics {
      contentDescription = "Spotted Myth Egg"
    }
  ) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Warm radial halo
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(spotColor.copy(alpha = 0.36f), Color.Transparent),
        center = Offset(cx, cy),
        radius = w * 0.56f
      ),
      radius = w * 0.56f,
      center = Offset(cx, cy)
    )

    // Cream-white spotted eggshell
    val eggPath = Path().apply {
      moveTo(cx, h * 0.08f)
      cubicTo(w * 0.80f, h * 0.08f, w * 0.88f, h * 0.62f, w * 0.78f, h * 0.82f)
      cubicTo(w * 0.68f, h * 0.94f, w * 0.32f, h * 0.94f, w * 0.22f, h * 0.82f)
      cubicTo(w * 0.12f, h * 0.62f, w * 0.20f, h * 0.08f, cx, h * 0.08f)
      close()
    }
    drawPath(
      path = eggPath,
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFCF2), Color(0xFFEEE8D8), Color(0xFFCFC7B3))
      )
    )

    // Bold signature egg spots
    drawOval(
      color = spotColor,
      topLeft = Offset(w * 0.25f, h * 0.30f),
      size = Size(w * 0.18f, h * 0.20f)
    )
    drawOval(
      color = spotColor,
      topLeft = Offset(w * 0.55f, h * 0.24f),
      size = Size(w * 0.20f, h * 0.18f)
    )
    drawOval(
      color = spotColor.copy(alpha = 0.92f),
      topLeft = Offset(w * 0.44f, h * 0.56f),
      size = Size(w * 0.22f, h * 0.21f)
    )
    drawCircle(
      color = spotColor.copy(alpha = 0.85f),
      radius = w * 0.065f,
      center = Offset(w * 0.31f, h * 0.68f)
    )

    // Egg outline & gloss
    drawPath(
      path = eggPath,
      color = spotColor.copy(alpha = 0.72f),
      style = Stroke(width = 1.4.dp.toPx())
    )
    drawOval(
      color = Color.White.copy(alpha = 0.58f),
      topLeft = Offset(w * 0.33f, h * 0.18f),
      size = Size(w * 0.12f, h * 0.18f)
    )

    // Hairline cracks when missed streak days accrue
    if (crackLevel > 0) {
      val crackPath = Path().apply {
        moveTo(cx - w * 0.09f, h * 0.32f)
        lineTo(cx + w * 0.05f, h * 0.46f)
        lineTo(cx - w * 0.05f, h * 0.61f)
        if (crackLevel >= 3) {
          lineTo(cx + w * 0.09f, h * 0.76f)
        }
      }
      drawPath(
        path = crackPath,
        color = Color(0xFF14110F),
        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
      )
    }
  }
}

/**
 * Original cute mini dragon/dino hatchling emerging out of a cracked spotted eggshell.
 * Crest size and glow scale up as the companion levels from Hatchling -> Apex.
 */
@Composable
fun HatchlingCompanionGlyph(
  tier: MythEggTier,
  stage: HatchlingStage,
  animateBounce: Boolean = true,
  modifier: Modifier = Modifier
) {
  val bodyColor = hatchlingBodyColor(tier)
  val crestColor = hatchlingCrestColor(tier)
  val infinite = rememberInfiniteTransition(label = "hatchling_idle")
  val bob by infinite.animateFloat(
    initialValue = 0f,
    targetValue = -3.5f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "hatchling_bob"
  )
  val offsetY = if (animateBounce) bob else 0f

  Canvas(
    modifier = modifier.semantics {
      contentDescription = "${stage.label} ${tier.label} hatchling companion"
    }
  ) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val headY = h * 0.38f + offsetY * (h / 60f)

    // Soft aura behind higher-stage companions
    if (stage != HatchlingStage.BABY) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(bodyColor.copy(alpha = 0.32f), Color.Transparent),
          center = Offset(cx, headY + h * 0.06f),
          radius = w * 0.54f
        ),
        radius = w * 0.54f,
        center = Offset(cx, headY + h * 0.06f)
      )
    }

    // Back dorsal crest spines (grow taller as companion levels up)
    val spineScale = when (stage) {
      HatchlingStage.BABY -> 0.7f
      HatchlingStage.FLEDGLING -> 0.95f
      HatchlingStage.WARDEN -> 1.15f
      HatchlingStage.APEX -> 1.35f
    }
    listOf(0.24f to -0.05f, 0.36f to -0.09f, 0.49f to -0.04f).forEachIndexed { idx, (xFrac, yShift) ->
      val sx = w * xFrac
      val sy = headY - h * (0.14f + (idx == 1).let { if (it) 0.06f else 0f }) + yShift * h * 0.3f
      drawCircle(
        color = crestColor,
        radius = w * 0.062f * spineScale,
        center = Offset(sx, sy)
      )
    }

    // Head & rounded friendly snout
    drawCircle(
      brush = Brush.verticalGradient(
        listOf(bodyColor.copy(alpha = 0.95f), bodyColor)
      ),
      radius = w * 0.23f,
      center = Offset(cx - w * 0.03f, headY)
    )
    drawOval(
      color = bodyColor,
      topLeft = Offset(cx + w * 0.02f, headY - h * 0.06f),
      size = Size(w * 0.30f, h * 0.24f)
    )

    // Cream cheek & belly patch
    drawOval(
      color = Color(0xFFFFF8E8),
      topLeft = Offset(cx - w * 0.11f, headY + h * 0.05f),
      size = Size(w * 0.29f, h * 0.19f)
    )
    // Cute round rosy/warm cheek spot
    drawCircle(
      color = crestColor.copy(alpha = 0.65f),
      radius = w * 0.048f,
      center = Offset(cx - w * 0.07f, headY + h * 0.09f)
    )

    // Expressive eye with white sparkle
    val eyeCenter = Offset(cx + w * 0.02f, headY - h * 0.07f)
    drawOval(
      color = Color(0xFFFFFDF7),
      topLeft = Offset(eyeCenter.x - w * 0.075f, eyeCenter.y - h * 0.095f),
      size = Size(w * 0.15f, h * 0.19f)
    )
    drawOval(
      color = Color(0xFF141317),
      topLeft = Offset(eyeCenter.x - w * 0.042f, eyeCenter.y - h * 0.06f),
      size = Size(w * 0.09f, h * 0.125f)
    )
    drawCircle(
      color = Color.White,
      radius = w * 0.024f,
      center = Offset(eyeCenter.x - w * 0.015f, eyeCenter.y - h * 0.03f)
    )

    // Tiny friendly smile line
    drawArc(
      color = Color(0xFF1B1917),
      startAngle = 20f,
      sweepAngle = 120f,
      useCenter = false,
      topLeft = Offset(cx + w * 0.08f, headY + h * 0.05f),
      size = Size(w * 0.15f, h * 0.08f),
      style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
    )

    // Jagged cracked spotted eggshell cradle at bottom
    val shellTopY = h * 0.57f
    val shellPath = Path().apply {
      moveTo(w * 0.14f, shellTopY)
      lineTo(w * 0.27f, shellTopY + h * 0.09f)
      lineTo(w * 0.40f, shellTopY - h * 0.01f)
      lineTo(cx, shellTopY + h * 0.09f)
      lineTo(w * 0.63f, shellTopY - h * 0.01f)
      lineTo(w * 0.74f, shellTopY + h * 0.08f)
      lineTo(w * 0.86f, shellTopY)
      cubicTo(w * 0.88f, h * 0.88f, w * 0.70f, h * 0.94f, cx, h * 0.94f)
      cubicTo(w * 0.30f, h * 0.94f, w * 0.12f, h * 0.88f, w * 0.14f, shellTopY)
      close()
    }
    drawPath(
      path = shellPath,
      brush = Brush.verticalGradient(
        listOf(Color(0xFFFFFCF2), Color(0xFFE7E0CE))
      )
    )
    // Spots on the cracked shell base
    drawCircle(
      color = bodyColor,
      radius = w * 0.07f,
      center = Offset(w * 0.31f, h * 0.77f)
    )
    drawCircle(
      color = bodyColor,
      radius = w * 0.06f,
      center = Offset(w * 0.66f, h * 0.76f)
    )
    drawPath(
      path = shellPath,
      color = bodyColor.copy(alpha = 0.75f),
      style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
    )

    // Apex crown glint
    if (stage == HatchlingStage.APEX) {
      drawCircle(
        color = AmberGold,
        radius = w * 0.045f,
        center = Offset(cx, h * 0.10f + offsetY * (h / 60f))
      )
    }
  }
}

/**
 * Animated hatch celebration dialog shown strictly inside Crucible Ledger (CL)
 * when a spotted Myth Egg cracks open to reveal a new hatchling companion + loot.
 */
@Composable
fun HatchlingRevealDialog(
  hatched: HatchedMythEgg,
  companion: HatchlingCompanion,
  onDismiss: () -> Unit
) {
  var popped by remember(hatched.eggNumber) { mutableStateOf(false) }
  LaunchedEffect(hatched.eggNumber) { popped = true }
  val popScale by animateFloatAsState(
    targetValue = if (popped) 1f else 0.35f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "hatch_reveal_scale"
  )
  val accent = hatched.tier.color

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = BasaltSurface,
      border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f)),
      modifier = Modifier
        .fillMaxWidth()
        .scale(popScale)
        .testTag("hatchling_reveal_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              listOf(accent.copy(alpha = 0.18f), Color.Transparent, ObsidianVoid.copy(alpha = 0.55f))
            )
          )
          .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "EGG #${hatched.eggNumber} HATCHED!",
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          letterSpacing = 1.6.sp,
          color = accent
        )

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(116.dp)
            .background(
              Brush.radialGradient(
                listOf(accent.copy(alpha = 0.25f), Color.Transparent)
              ),
              shape = CircleShape
            )
        ) {
          HatchlingCompanionGlyph(
            tier = hatched.tier,
            stage = companion.stage,
            animateBounce = true,
            modifier = Modifier.size(104.dp)
          )
        }

        Text(
          text = companion.name,
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          color = AlabasterWhite
        )
        Text(
          text = "${companion.species} · ${hatched.tier.label}",
          fontFamily = CormorantGaramondFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 15.sp,
          color = accent
        )

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = SmokedObsidian,
          border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            Text(
              text = "LOOT & SAVED PROGRESS",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 8.5.sp,
              letterSpacing = 1.sp,
              color = AmberGold
            )
            Text(
              text = "Primary card: ${hatched.shardAwardedCode} ${hatched.shardAwardedTitle}",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 11.sp,
              color = AlabasterWhite
            )
            if (hatched.extraShardLabels.isNotEmpty()) {
              Text(
                text = "Bonus cards: ${hatched.extraShardLabels.joinToString(", ")}",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 10.sp,
                color = EmpiricalCyan
              )
            }
            Text(
              text = "Relic: ${hatched.relicName} · ${hatched.thermalEssenceLabel} · +${hatched.veinBonusMillions}M veins",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = MutedSlate
            )
            if (hatched.oracleOutcome != null) {
              Text(
                text = hatched.oracleOutcome,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = AmberGold
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${companion.name} now saves your anvil strikes, daily claims, and Ritual blessings.",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 10.sp,
              color = SurplusGreen,
              textAlign = TextAlign.Start
            )
          }
        }

        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = AmberGold,
            contentColor = OnAmberGold
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("hatchling_reveal_keep_button")
        ) {
          Text(
            text = "Keep ${companion.name}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }
    }
  }
}
