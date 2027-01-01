package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlin.math.sin

private data class SceneBeat(
  val lines: List<String>,
  val emphasized: Boolean = false
)

private val crucibleIntroBeats = listOf(
  SceneBeat(
    lines = listOf(
      "In the deep forge where intention meets outcome, the Crucible Ledger waits.",
      "It is not a book.\nIt is not a ledger in the ordinary sense.\nIt is the blackened, living anvil upon which every proposal, every trade-off, every fragile human wager is struck, tested, and either tempered or broken."
    )
  ),
  SceneBeat(
    lines = listOf(
      "Within its depths sleep more than sixteen hundred cards — each one a fragment of possibility, a shard of policy, a single measured desire. Alone they are only potential. Combined, they become something far older and more dangerous: living compounds of consequence.",
      "You do not simply play these cards.\nYou forge them."
    ),
    emphasized = true
  ),
  SceneBeat(
    lines = listOf(
      "Two cards touch and the metal sings.\nThree cards braid and a new alloy is born.\nFive, seven, twelve cards interlock and the Crucible itself begins to remember the shape of what you have made. Rate shifts appear like heat-lines across the surface. Fund allocations crystallize into glowing veins. Cycle checkpoints burn themselves into the metal as permanent scars.",
      "Every combination is recorded.\nEvery recording is irreversible.\nEvery irreversible mark changes the temperature of the next forging."
    )
  ),
  SceneBeat(
    lines = listOf(
      "This is the Crucible Ledger:\nthe place where Global Opinion is no longer opinion,\nwhere the Brief stops being theory,\nwhere the Forum’s voices are finally weighed in actual fire.",
      "Step forward only if you are prepared to see your own intentions melt, reform, and return to you altered — heavier, sharper, and permanently inscribed."
    ),
    emphasized = true
  ),
  SceneBeat(
    lines = listOf(
      "The Ledger does not forget.\nThe forge is already hot.\nThe cards are waiting to be combined."
    )
  )
)

/**
 * Full-screen atmospheric opening scene shown the first time a delegate opens Crucible Forge.
 * Presents drifting forge embers, a glowing heat-line across blackened steel, staged prose,
 * and a clear Begin CTA (plus quiet Skip).
 */
@Composable
fun CrucibleIntroScene(
  onBegin: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBegin)

  var visibleBeats by remember { mutableIntStateOf(1) }
  LaunchedEffect(Unit) {
    for (i in 2..crucibleIntroBeats.size) {
      delay(650L)
      visibleBeats = i
    }
  }

  val infinite = rememberInfiniteTransition(label = "crucible_scene_embers")
  val drift by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 12000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "ember_drift"
  )
  val pulse by infinite.animateFloat(
    initialValue = 0.45f,
    targetValue = 0.95f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "heat_pulse"
  )

  val scrollState = rememberScrollState()
  val embers = remember {
    List(22) { idx ->
      Triple(
        ((idx * 37 + 13) % 100) / 100f,
        ((idx * 53 + 7) % 100) / 100f,
        1.4f + (idx % 4) * 0.75f
      )
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF060505))
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .testTag("crucible_intro_scene")
  ) {
    // Living blackened-anvil backdrop with drifting forge embers and molten heat-line
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(
            Color(0xFF060505),
            Color(0xFF140D09),
            Color(0xFF090606)
          )
        )
      )

      // Bottom furnace glow
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            WarningAmber.copy(alpha = 0.22f * pulse),
            AmberGold.copy(alpha = 0.08f * pulse),
            Color.Transparent
          ),
          center = Offset(w / 2f, h * 0.96f),
          radius = w * 0.85f
        ),
        radius = w * 0.85f,
        center = Offset(w / 2f, h * 0.96f)
      )

      // Slow heat-line across the dark anvil surface
      val lineY = h * 0.19f
      drawLine(
        brush = Brush.horizontalGradient(
          colors = listOf(
            Color.Transparent,
            AmberGold.copy(alpha = 0.55f * pulse),
            WarningAmber.copy(alpha = 0.82f * pulse),
            AmberGold.copy(alpha = 0.55f * pulse),
            Color.Transparent
          )
        ),
        start = Offset(w * 0.08f, lineY),
        end = Offset(w * 0.92f, lineY),
        strokeWidth = 2f
      )

      // Rising ember sparks
      embers.forEachIndexed { idx, (baseX, startY, radius) ->
        val progress = (startY - drift + 1f) % 1f
        val sway = sin((progress * 10f) + idx) * (w * 0.025f)
        val alpha = ((1f - progress) * 0.78f).coerceIn(0f, 0.78f)
        drawCircle(
          color = (if (idx % 3 == 0) WarningAmber else AmberGold).copy(alpha = alpha),
          radius = radius * density,
          center = Offset(baseX * w + sway, progress * h)
        )
      }
    }

    // Quiet top-right Skip button
    TextButton(
      onClick = onBegin,
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 6.dp, end = 8.dp)
        .minimumInteractiveComponentSize()
        .testTag("crucible_intro_skip_button")
    ) {
      Text(
        text = "Skip",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        color = MutedSlate
      )
    }

    // Staged prose column
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 24.dp, vertical = 48.dp)
        .widthIn(max = 580.dp)
        .align(Alignment.TopCenter),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Text(
          text = "CRUCIBLE LEDGER",
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 26.sp,
          letterSpacing = 2.8.sp,
          color = AmberGold,
          textAlign = TextAlign.Center
        )
        Text(
          text = "The Living Archive of Consequence",
          fontFamily = CormorantGaramondFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 18.sp,
          letterSpacing = 0.6.sp,
          color = AlabasterWhite.copy(alpha = 0.88f),
          textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      crucibleIntroBeats.forEachIndexed { idx, beat ->
        AnimatedVisibility(
          visible = visibleBeats > idx,
          enter = fadeIn(tween(durationMillis = 650)) +
            slideInVertically(tween(durationMillis = 650)) { it / 6 }
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            beat.lines.forEach { paragraph ->
              Text(
                text = paragraph,
                fontFamily = if (beat.emphasized) CormorantGaramondFontFamily else SpaceGroteskFontFamily,
                fontStyle = if (beat.emphasized) FontStyle.Italic else FontStyle.Normal,
                fontWeight = if (beat.emphasized) FontWeight.Medium else FontWeight.Normal,
                fontSize = if (beat.emphasized) 17.sp else 14.sp,
                lineHeight = if (beat.emphasized) 24.sp else 21.sp,
                color = if (beat.emphasized) {
                  AmberGold.copy(alpha = 0.94f)
                } else {
                  AlabasterWhite.copy(alpha = 0.86f)
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
              )
            }
            if (idx < crucibleIntroBeats.lastIndex) {
              HorizontalDivider(
                color = AmberGold.copy(alpha = 0.16f),
                modifier = Modifier.padding(horizontal = 44.dp, vertical = 2.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Button(
        onClick = onBegin,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.85f)),
        colors = ButtonDefaults.buttonColors(
          containerColor = AmberGold,
          contentColor = OnAmberGold
        ),
        modifier = Modifier
          .widthIn(min = 200.dp)
          .height(50.dp)
          .testTag("crucible_intro_begin_button")
      ) {
        Text(
          text = "Begin.",
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          letterSpacing = 1.6.sp
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
