package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.crucible.CrucibleAnvilAudio
import com.example.data.crucible.ForgeVerdict
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private data class FomercialBeat(
  val tag: String,
  val speaker: String,
  val dialogue: String,
  val headline: String,
  val subline: String,
  val accent: Color,
  val secondary: Color,
  val durationMs: Long = 2900L
)

private val FOMERCIAL_BEATS = listOf(
  FomercialBeat(
    tag = "CUT 01 · ORIGIN",
    speaker = "IRON HERALD",
    dialogue = "\"WAIT—HOLD THE ANVIL!\"",
    headline = "1,680 SHARDS.\nONE LIVING FORGE.",
    subline = "Two sing. Three braid. Twelve remember.",
    accent = AmberGold,
    secondary = EmpiricalCyan
  ),
  FomercialBeat(
    tag = "CUT 02 · 10/31",
    speaker = "KEEPER OF ASH",
    dialogue = "\"BEGAN 10/31. THREE EGGS HOT.\"",
    headline = "NINE STARTER\nSHARDS READY.",
    subline = "A new Myth Egg waits every single day.",
    accent = EmpiricalCyan,
    secondary = AmberGold
  ),
  FomercialBeat(
    tag = "CUT 03 · STAKES",
    speaker = "SHELL WATCHER",
    dialogue = "\"MISS A DAY? IT CRACKS.\"",
    headline = "STREAKS CLIMB.\nGAPS BITE BACK.",
    subline = "Farther streak losses lower every hatch result.",
    accent = DeficitRed,
    secondary = AmberGold
  ),
  FomercialBeat(
    tag = "CUT 04 · ORACLE",
    speaker = "TWIN SPARK",
    dialogue = "\"CALL THE TIER BEFORE IT BREAKS!\"",
    headline = "RELICS · VEINS\nBONUS SHARDS.",
    subline = "Guess today's hatch for +250 Oracle bonus.",
    accent = AetherViolet,
    secondary = SurplusGreen
  ),
  FomercialBeat(
    tag = "CUT 05 · CRUCIBLE",
    speaker = "THE LEDGER",
    dialogue = "\"NO UNDO. ONLY STEEL.\"",
    headline = "AFFECT WARRANT\nCRUCIBLE LEDGER",
    subline = "Strike the anvil. Burn the scar. Begin.",
    accent = AmberGold,
    secondary = SurplusGreen,
    durationMs = 3400L
  )
)

/**
 * High-energy original anime/crossover-style montage "fomercial" reel.
 * 100% original characters, micro-dialogue, speed-lines, kinetic impact flashes, and metallic chimes.
 */
@Composable
fun ForgeFomercialOverlay(
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onDismiss)

  var beatIndex by remember { mutableIntStateOf(0) }
  var replayToken by remember { mutableIntStateOf(0) }
  val impact = remember { Animatable(0f) }

  val infinite = rememberInfiniteTransition(label = "fomercial_lines")
  val spinPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "speed_lines"
  )

  val beat = FOMERCIAL_BEATS[beatIndex]

  LaunchedEffect(beatIndex, replayToken) {
    impact.snapTo(1f)
    CrucibleAnvilAudio.playAnvilStrike(
      cardCount = 3 + beatIndex * 2,
      verdict = if (beatIndex == 2) ForgeVerdict.FRACTURED else ForgeVerdict.TEMPERED
    )
    impact.animateTo(
      targetValue = 0f,
      animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
    )
    delay(beat.durationMs - 520L)
    if (beatIndex < FOMERCIAL_BEATS.lastIndex) {
      beatIndex += 1
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF050507))
      .clickable {
        if (beatIndex < FOMERCIAL_BEATS.lastIndex) beatIndex += 1 else onDismiss()
      }
      .testTag("forge_fomercial_overlay")
  ) {
    // Dynamic speed-lines & diagonal crossover impact canvas
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val cx = w / 2f
      val cy = h / 2f
      val radius = min(w, h) * 0.85f

      // Radial explosive backdrop
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(
            beat.accent.copy(alpha = 0.30f + impact.value * 0.32f),
            beat.secondary.copy(alpha = 0.14f),
            Color(0xFF050507)
          ),
          center = Offset(cx, cy),
          radius = radius
        )
      )

      // Diagonal manga/montage split slash
      val slashPath = Path().apply {
        moveTo(0f, h * 0.62f)
        lineTo(w, h * 0.34f)
        lineTo(w, h * 0.42f)
        lineTo(0f, h * 0.70f)
        close()
      }
      drawPath(slashPath, color = beat.secondary.copy(alpha = 0.18f + impact.value * 0.25f))

      // Radial speed-lines
      val spokeCount = 32
      for (i in 0 until spokeCount) {
        val angle = ((i * (360f / spokeCount)) + spinPhase * 18f) * (PI / 180.0)
        val innerR = radius * (0.34f + (i % 3) * 0.08f)
        val outerR = radius * 1.35f
        val start = Offset(
          cx + (cos(angle) * innerR).toFloat(),
          cy + (sin(angle) * innerR).toFloat()
        )
        val end = Offset(
          cx + (cos(angle) * outerR).toFloat(),
          cy + (sin(angle) * outerR).toFloat()
        )
        drawLine(
          color = if (i % 2 == 0) beat.accent.copy(alpha = 0.34f) else AlabasterWhite.copy(alpha = 0.16f),
          start = start,
          end = end,
          strokeWidth = (if (i % 4 == 0) 3.dp else 1.4.dp).toPx(),
          cap = StrokeCap.Round
        )
      }

      // Impact ring flash
      drawCircle(
        color = beat.accent.copy(alpha = 0.25f + impact.value * 0.55f),
        radius = min(w, h) * (0.28f + (1f - impact.value) * 0.24f),
        center = Offset(cx, cy),
        style = Stroke(width = (2.dp + 4.dp * impact.value).toPx())
      )
    }

    // White-gold impact strobe fade
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(beat.accent.copy(alpha = impact.value * 0.22f))
    )

    // Top controls: Progress & Skip
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        FOMERCIAL_BEATS.indices.forEach { i ->
          LinearProgressIndicator(
            progress = { if (i <= beatIndex) 1f else 0f },
            color = if (i == beatIndex) beat.accent else AlabasterWhite.copy(alpha = 0.55f),
            trackColor = Color.White.copy(alpha = 0.16f),
            modifier = Modifier
              .weight(1f)
              .height(3.dp)
              .clip(RoundedCornerShape(3.dp))
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = Color.Black.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, beat.accent.copy(alpha = 0.7f))
        ) {
          Text(
            text = "${beat.tag} · ORIGINAL REEL",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            letterSpacing = 1.sp,
            color = beat.accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }

        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_fomercial_button")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close montage reel",
            tint = AlabasterWhite
          )
        }
      }
    }

    // Center kinetic punch panel
    val scale = 1f + impact.value * 0.08f
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.Center)
        .padding(horizontal = 24.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
    ) {
      // Micro-dialogue bubble
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0E0D11),
        border = BorderStroke(1.5.dp, beat.accent),
        modifier = Modifier.graphicsLayer { rotationZ = -2f }
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
          Text(
            text = beat.speaker,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            color = beat.secondary
          )
          Text(
            text = beat.dialogue,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            fontSize = 15.sp,
            color = AlabasterWhite,
            textAlign = TextAlign.Center
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = beat.headline,
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 31.sp,
        lineHeight = 36.sp,
        letterSpacing = 1.2.sp,
        color = AlabasterWhite,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = beat.subline,
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 14.sp,
        color = beat.accent,
        textAlign = TextAlign.Center
      )
    }

    // Bottom action bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomCenter)
        .padding(horizontal = 20.dp, vertical = 22.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        onClick = {
          beatIndex = 0
          replayToken += 1
        },
        shape = RoundedCornerShape(10.dp),
        color = Color.Black.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, beat.accent.copy(alpha = 0.55f))
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Replay,
            contentDescription = "Replay montage",
            tint = beat.accent,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Replay",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = AlabasterWhite
          )
        }
      }

      Button(
        onClick = {
          if (beatIndex < FOMERCIAL_BEATS.lastIndex) beatIndex += 1 else onDismiss()
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = beat.accent,
          contentColor = OnAmberGold
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("fomercial_next_button")
      ) {
        Text(
          text = if (beatIndex < FOMERCIAL_BEATS.lastIndex) "Next Cut (${beatIndex + 1}/${FOMERCIAL_BEATS.size})" else "Enter the Forge",
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp
        )
      }
    }
  }
}
