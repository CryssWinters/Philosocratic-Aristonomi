package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.crucible.MAX_SAVED_OYSTERS
import com.example.data.crucible.OysterRitualState
import com.example.data.crucible.RitualDefenseTier
import com.example.data.crucible.RitualLogEntry
import com.example.data.crucible.TEMPERED_SWEET_SPOT_C
import com.example.data.crucible.formatMonthShort
import com.example.data.crucible.isFirstOfMonthToday
import com.example.data.crucible.nextFirstOfMonthLabel
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SurplusGreen

@Composable
fun RitualRoomCard(
  ritualState: OysterRitualState,
  canClaimThisMonth: Boolean,
  forgeTempC: Int,
  lastRitualEvent: Pair<Long, RitualLogEntry>?,
  onClaimMonthlyOyster: () -> Unit,
  onPerformRitual: (Int) -> Unit,
  onDismissRitualEvent: () -> Unit,
  modifier: Modifier = Modifier
) {
  var ritualRoomExpanded by remember { mutableStateOf(true) }
  val isFirstToday = remember { isFirstOfMonthToday() }
  val nextReset = remember { nextFirstOfMonthLabel() }
  val bankFull = ritualState.savedOysters >= MAX_SAVED_OYSTERS

  val accentColor = when {
    ritualState.savedOysters >= MAX_SAVED_OYSTERS -> SurplusGreen
    ritualState.activeWardCharges > 0 -> ritualState.activeDefenseTier?.color ?: EmpiricalCyan
    canClaimThisMonth && isFirstToday -> AmberGold
    else -> EmpiricalCyan
  }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.58f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("ritual_room_card")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            listOf(
              accentColor.copy(alpha = 0.09f),
              Color.Transparent,
              ObsidianVoid.copy(alpha = 0.35f)
            )
          )
        )
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
      // Header Row: Oyster Shell Canvas + Title + 1st-of-month badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OysterShellGlyph(
          savedOysters = ritualState.savedOysters,
          accentColor = accentColor,
          pulseActive = canClaimThisMonth || ritualState.savedOysters >= MAX_SAVED_OYSTERS,
          modifier = Modifier.size(58.dp)
        )

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          Text(
            text = "OYSTER OF CONCENTRATE",
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "1st-of-month pearl · bank up to 3x months",
            fontFamily = CormorantGaramondFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            color = AlabasterWhite.copy(alpha = 0.85f)
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            val badgeText = when {
              bankFull -> "BANK FULL 3/3"
              canClaimThisMonth && isFirstToday -> "1ST OF MONTH READY"
              canClaimThisMonth -> "MONTHLY OYSTER READY"
              else -> "NEXT: $nextReset"
            }
            val badgeColor = when {
              bankFull -> SurplusGreen
              canClaimThisMonth -> AmberGold
              else -> MutedSlate
            }
            Surface(
              shape = RoundedCornerShape(5.dp),
              color = badgeColor.copy(alpha = 0.16f),
              border = BorderStroke(0.75.dp, badgeColor.copy(alpha = 0.55f))
            ) {
              Text(
                text = badgeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = badgeColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
            Text(
              text = "${ritualState.savedOysters}/$MAX_SAVED_OYSTERS saved",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = MutedSlate
            )
          }
        }
      }

      // 3-Slot Monthly Pearl Bank
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        for (slotIndex in 0 until MAX_SAVED_OYSTERS) {
          val filled = slotIndex < ritualState.savedOysters
          val monthLabel = ritualState.savedMonthKeys.getOrNull(slotIndex)
            ?.let { formatMonthShort(it) }
            ?: if (filled) "Saved" else "Empty"
          val slotColor = when {
            filled && ritualState.savedOysters == MAX_SAVED_OYSTERS -> SurplusGreen
            filled -> EmpiricalCyan
            else -> OutlineBorder
          }
          Surface(
            shape = RoundedCornerShape(9.dp),
            color = if (filled) slotColor.copy(alpha = 0.14f) else SmokedObsidian,
            border = BorderStroke(1.dp, slotColor.copy(alpha = if (filled) 0.72f else 0.5f)),
            modifier = Modifier
              .weight(1f)
              .semantics {
                contentDescription = "Month slot ${slotIndex + 1}: $monthLabel"
              }
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(14.dp)
                  .background(
                    brush = if (filled) {
                      Brush.radialGradient(
                        listOf(AlabasterWhite, slotColor, slotColor.copy(alpha = 0.4f))
                      )
                    } else {
                      Brush.radialGradient(listOf(DimSlate.copy(alpha = 0.2f), Color.Transparent))
                    },
                    shape = CircleShape
                  )
              )
              Text(
                text = "MO ${slotIndex + 1}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 8.sp,
                color = if (filled) slotColor else DimSlate
              )
              Text(
                text = monthLabel,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 10.sp,
                fontWeight = if (filled) FontWeight.SemiBold else FontWeight.Normal,
                color = if (filled) AlabasterWhite else DimSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      // Claim Button
      Button(
        onClick = onClaimMonthlyOyster,
        enabled = canClaimThisMonth,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = AmberGold,
          contentColor = OnAmberGold,
          disabledContainerColor = SmokedObsidian,
          disabledContentColor = MutedSlate
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("claim_monthly_oyster_button")
      ) {
        Text(
          text = when {
            bankFull -> "BANK FULL (3/3) · USE IN RITUAL ROOM"
            canClaimThisMonth && isFirstToday -> "CLAIM 1ST-OF-MONTH OYSTER (+1)"
            canClaimThisMonth -> "CLAIM THIS MONTH'S OYSTER (+1)"
            else -> "CLAIMED THIS MONTH · NEXT $nextReset"
          },
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          letterSpacing = 0.5.sp
        )
      }

      // Active Ward Status Strip
      if (ritualState.activeWardCharges > 0 || ritualState.fracturesBlocked > 0 || ritualState.decayShielded > 0) {
        val activeColor = ritualState.activeDefenseTier?.color ?: MutedSlate
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = activeColor.copy(alpha = 0.11f),
          border = BorderStroke(1.dp, activeColor.copy(alpha = 0.45f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("active_ward_status_strip")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = if (ritualState.activeWardCharges > 0) Icons.Default.VerifiedUser else Icons.Default.Shield,
              contentDescription = "Active Ritual Room defense status",
              tint = activeColor,
              modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (ritualState.activeWardCharges > 0) {
                  "${ritualState.activeDefenseTier?.label ?: "Active Ward"} · ${ritualState.activeWardCharges} charges left"
                } else {
                  "No active ward charges"
                },
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = AlabasterWhite
              )
              Text(
                text = "Fractures blocked: ${ritualState.fracturesBlocked}  ·  Decay days shielded: ${ritualState.decayShielded}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = MutedSlate
              )
            }
          }
        }
      }

      // Last Ritual Banner
      AnimatedVisibility(visible = lastRitualEvent != null) {
        val entry = lastRitualEvent?.second
        if (entry != null) {
          Surface(
            shape = RoundedCornerShape(9.dp),
            color = entry.tier.color.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, entry.tier.color.copy(alpha = 0.65f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("last_ritual_banner")
          ) {
            Row(
              modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "RITE #${entry.entryNumber} · ${entry.tier.label.uppercase()}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = entry.tier.color
                )
                Text(
                  text = entry.note,
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 11.sp,
                  color = AlabasterWhite
                )
              }
              IconButton(
                onClick = onDismissRitualEvent,
                modifier = Modifier.testTag("dismiss_ritual_banner")
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Dismiss ritual banner",
                  tint = MutedSlate,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }

      HorizontalDivider(color = OutlineBorder.copy(alpha = 0.65f))

      // Collapsible Ritual Room Header
      Surface(
        onClick = { ritualRoomExpanded = !ritualRoomExpanded },
        shape = RoundedCornerShape(8.dp),
        color = SmokedObsidian.copy(alpha = 0.7f),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("toggle_ritual_room")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "RITUAL ROOM",
              fontFamily = CinzelFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              letterSpacing = 1.4.sp,
              color = AlabasterWhite
            )
            Text(
              text = "Save 3x Oysters to unlock Sovereign Concentrate · Heat target ${TEMPERED_SWEET_SPOT_C}°C (now ${forgeTempC}°C)",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = MutedSlate,
              maxLines = 2
            )
          }
          Icon(
            imageVector = if (ritualRoomExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (ritualRoomExpanded) "Collapse Ritual Room" else "Expand Ritual Room",
            tint = accentColor,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      AnimatedVisibility(visible = ritualRoomExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          RitualDefenseTier.entries.forEach { tier ->
            val canAfford = ritualState.savedOysters >= tier.oystersCost
            val isStrongest = tier == RitualDefenseTier.SOVEREIGN_CONCENTRATE
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isStrongest) tier.color.copy(alpha = 0.08f) else SmokedObsidian,
              border = BorderStroke(
                width = if (isStrongest) 1.25.dp else 1.dp,
                color = if (canAfford) tier.color.copy(alpha = 0.78f) else OutlineBorder.copy(alpha = 0.65f)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ritual_tier_${tier.oystersCost}x")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    Text(
                      text = tier.label,
                      fontFamily = SpaceGroteskFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                      color = if (canAfford) tier.color else AlabasterWhite.copy(alpha = 0.7f)
                    )
                    if (isStrongest) {
                      Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = tier.color.copy(alpha = 0.2f)
                      ) {
                        Text(
                          text = "STRONGEST DEF",
                          fontFamily = JetBrainsMonoFontFamily,
                          fontSize = 7.5.sp,
                          fontWeight = FontWeight.Bold,
                          color = tier.color,
                          modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                      }
                    }
                  }
                  Text(
                    text = tier.summary,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 10.sp,
                    color = MutedSlate
                  )
                }

                Button(
                  onClick = { onPerformRitual(tier.oystersCost) },
                  enabled = canAfford,
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = tier.color,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = ObsidianVoid.copy(alpha = 0.65f),
                    disabledContentColor = DimSlate
                  ),
                  contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                  modifier = Modifier
                    .height(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("ritual_apply_${tier.oystersCost}x")
                ) {
                  Text(
                    text = "Apply ${tier.oystersCost}x",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                  )
                }
              }
            }
          }

          if (ritualState.ritualLog.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "RITUAL CHRONICLE",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              letterSpacing = 1.sp,
              color = MutedSlate
            )
            ritualState.ritualLog.take(4).forEach { log ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(ObsidianVoid.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(7.dp)
                    .background(log.tier.color, CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "#${log.entryNumber} ${log.tier.label} (-${log.oystersSpent}x) · ${log.dateKey}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = log.tier.color
                  )
                  Text(
                    text = log.note,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 10.sp,
                    color = AlabasterWhite.copy(alpha = 0.85f)
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OysterShellGlyph(
  savedOysters: Int,
  accentColor: Color,
  pulseActive: Boolean,
  modifier: Modifier = Modifier
) {
  val transition = rememberInfiniteTransition(label = "oyster_pulse")
  val glow by transition.animateFloat(
    initialValue = 0.55f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "oyster_glow"
  )
  val alphaFactor = if (pulseActive) glow else 0.72f

  Canvas(
    modifier = modifier.semantics {
      contentDescription = "Oyster of Concentrate shell holding $savedOysters of $MAX_SAVED_OYSTERS pearls"
    }
  ) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Soft nacre aura
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(accentColor.copy(alpha = 0.28f * alphaFactor), Color.Transparent),
        center = Offset(cx, cy),
        radius = w * 0.56f
      ),
      radius = w * 0.56f,
      center = Offset(cx, cy)
    )

    // Upper shell arc
    val topShell = Path().apply {
      moveTo(w * 0.12f, cy + h * 0.04f)
      cubicTo(w * 0.16f, h * 0.12f, w * 0.84f, h * 0.12f, w * 0.88f, cy + h * 0.04f)
      quadraticTo(cx, cy - h * 0.06f, w * 0.12f, cy + h * 0.04f)
      close()
    }
    drawPath(
      path = topShell,
      brush = Brush.verticalGradient(
        listOf(Color(0xFF2B2830), Color(0xFF141317))
      )
    )
    drawPath(
      path = topShell,
      color = accentColor.copy(alpha = 0.65f),
      style = Stroke(width = 1.6f)
    )

    // Lower cradle shell
    val bottomShell = Path().apply {
      moveTo(w * 0.10f, cy + h * 0.04f)
      cubicTo(w * 0.18f, h * 0.88f, w * 0.82f, h * 0.88f, w * 0.90f, cy + h * 0.04f)
      quadraticTo(cx, cy + h * 0.20f, w * 0.10f, cy + h * 0.04f)
      close()
    }
    drawPath(
      path = bottomShell,
      brush = Brush.verticalGradient(
        listOf(Color(0xFF1D1C22), Color(0xFF0A0A0C))
      )
    )
    drawPath(
      path = bottomShell,
      color = accentColor.copy(alpha = 0.72f),
      style = Stroke(width = 1.8f)
    )

    // Three pearl sockets inside the shell
    val pearlOffsets = listOf(
      Offset(cx - w * 0.18f, cy + h * 0.07f),
      Offset(cx, cy + h * 0.02f),
      Offset(cx + w * 0.18f, cy + h * 0.07f)
    )
    pearlOffsets.forEachIndexed { idx, pt ->
      val filled = idx < savedOysters
      val r = if (idx == 1) w * 0.095f else w * 0.08f
      if (filled) {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color.White,
              accentColor.copy(alpha = alphaFactor),
              accentColor.copy(alpha = 0.35f)
            ),
            center = Offset(pt.x - r * 0.25f, pt.y - r * 0.25f),
            radius = r * 1.4f
          ),
          radius = r,
          center = pt
        )
      } else {
        drawCircle(
          color = Color.White.copy(alpha = 0.14f),
          radius = r * 0.78f,
          center = pt,
          style = Stroke(width = 1.2f)
        )
      }
    }
  }
}
