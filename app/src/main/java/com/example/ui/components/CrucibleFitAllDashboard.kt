package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.crucible.MAX_ANVIL_CARDS
import com.example.data.crucible.MAX_SAVED_OYSTERS
import com.example.data.crucible.MIN_ANVIL_CARDS
import com.example.data.crucible.RitualDefenseTier
import com.example.data.crucible.TOTAL_FORGE_CARDS
import com.example.data.crucible.activeHatchling
import com.example.data.crucible.hatchlingForEgg
import com.example.data.crucible.hatchlingXpFraction
import com.example.data.crucible.thermalColorForTemp
import com.example.data.crucible.thermalLabelForTemp
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen
import com.example.viewmodel.CrucibleForgeViewModel
import java.util.Locale

/**
 * Compact single-screen "Fit All" overview inside Crucible Ledger.
 * Places the Living Anvil, Myth Eggs, Oyster of Concentrate / Ritual Room,
 * Anvil strike status, and related CL pages (Log, Codex, Web Forging) into one view.
 */
@Composable
fun CrucibleFitAllDashboard(
  forgeViewModel: CrucibleForgeViewModel,
  logEntryCount: Int,
  onExpandFullForge: () -> Unit,
  onOpenLog: () -> Unit,
  onOpenCodex: () -> Unit,
  onOpenWebForging: () -> Unit,
  modifier: Modifier = Modifier
) {
  val haptics = LocalHapticFeedback.current
  val archive by forgeViewModel.archive.collectAsState()
  val anvilCards by forgeViewModel.anvilCards.collectAsState()
  val dealtHand by forgeViewModel.dealtHand.collectAsState()
  val preview by forgeViewModel.forgePreview.collectAsState()
  val audioMuted by forgeViewModel.audioMuted.collectAsState()
  val mythEggs by forgeViewModel.mythEggs.collectAsState()
  val projectedEgg by forgeViewModel.projectedEgg.collectAsState()
  val canClaimEgg by forgeViewModel.canClaimDailyEgg.collectAsState()
  val lastHatchEvent by forgeViewModel.lastHatchEvent.collectAsState()
  val oysterRitual by forgeViewModel.oysterRitual.collectAsState()
  val canClaimOyster by forgeViewModel.canClaimMonthlyOyster.collectAsState()
  val activeCompanion = mythEggs.activeHatchling()

  val emberColor = thermalColorForTemp(archive.temperatureC)
  val veinSign = if (archive.totalFundVeinsMillions >= 0) "+" else ""

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .padding(12.dp)
      .testTag("crucible_fit_all_dashboard"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // 1. Living Anvil Compact Readout
    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0909)),
      border = BorderStroke(1.dp, emberColor.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(emberColor.copy(alpha = 0.14f), Color.Transparent, emberColor.copy(alpha = 0.08f))
            )
          )
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${archive.temperatureC}°C · ${thermalLabelForTemp(archive.temperatureC)}",
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = AlabasterWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "RATE ${String.format(Locale.US, "%.1f", archive.currentRatePercent)}%  ·  ${archive.scars.size} SCARS  ·  VEINS $veinSign${String.format(Locale.US, "%.1f", archive.totalFundVeinsMillions)}M",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = emberColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "$TOTAL_FORGE_CARDS cards · ${archive.cardFragments.size} fragments · ${dealtHand.size} in hand",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 10.sp,
            color = MutedSlate
          )
        }
        IconButton(
          onClick = { forgeViewModel.toggleAudioMuted() },
          modifier = Modifier.testTag("fit_all_audio_toggle")
        ) {
          Icon(
            imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = if (audioMuted) "Unmute anvil chimes" else "Mute anvil chimes",
            tint = if (audioMuted) DimSlate else emberColor,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }

    // 2. Two-column Core Systems Row: Myth Eggs + Oyster/Ritual Room
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Myth Eggs Card
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
        border = BorderStroke(1.dp, projectedEgg.tier.color.copy(alpha = 0.55f)),
        modifier = Modifier
          .weight(1f)
          .fillMaxSize()
          .testTag("fit_all_myth_eggs_card")
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              if (activeCompanion != null) {
                HatchlingCompanionGlyph(
                  tier = activeCompanion.tier,
                  stage = activeCompanion.stage,
                  animateBounce = true,
                  modifier = Modifier.size(40.dp)
                )
              } else {
                SpottedMythEggGlyph(
                  spotColor = projectedEgg.tier.color,
                  crackLevel = projectedEgg.effectiveMissedDays.coerceAtMost(5),
                  modifier = Modifier.size(38.dp)
                )
              }
              Column {
                Text(
                  text = "MYTH EGGS",
                  fontFamily = CinzelFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  letterSpacing = 1.sp,
                  color = projectedEgg.tier.color
                )
                Text(
                  text = "${mythEggs.availableEggs} eggs",
                  fontFamily = CinzelFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 19.sp,
                  color = AlabasterWhite
                )
              }
            }

            if (activeCompanion != null) {
              Text(
                text = "${activeCompanion.name} · ${activeCompanion.stage.label} (${activeCompanion.xp} XP)",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = activeCompanion.tier.color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              LinearProgressIndicator(
                progress = { hatchlingXpFraction(activeCompanion.xp) },
                color = activeCompanion.tier.color,
                trackColor = SmokedObsidian,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(4.dp)
              )
              Text(
                text = "S:${activeCompanion.scarsWitnessed} · C:${activeCompanion.eggsClaimedTogether} · R:${activeCompanion.ritualsBlessed}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 8.5.sp,
                color = MutedSlate
              )
            } else {
              Text(
                text = "${projectedEgg.tier.label} · ${projectedEgg.integrityPercent}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = projectedEgg.tier.color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "Hatch an egg to meet your companion!",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 9.5.sp,
                color = MutedSlate
              )
            }
            Text(
              text = "Streak ${mythEggs.currentStreakDays}d · Missed ${projectedEgg.effectiveMissedDays}d",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 8.5.sp,
              color = DimSlate
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                forgeViewModel.claimDailyMythEgg()
              },
              enabled = canClaimEgg,
              shape = RoundedCornerShape(8.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = AmberGold,
                contentColor = OnAmberGold,
                disabledContainerColor = SmokedObsidian,
                disabledContentColor = MutedSlate
              ),
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("fit_all_claim_egg")
            ) {
              Text(
                text = if (canClaimEgg) "Claim Daily" else "Claimed",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
              )
            }
            OutlinedButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                forgeViewModel.hatchMythEgg()
              },
              enabled = mythEggs.availableEggs > 0,
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, if (mythEggs.availableEggs > 0) projectedEgg.tier.color else OutlineBorder),
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("fit_all_hatch_egg")
            ) {
              Text(
                text = "Hatch (${mythEggs.availableEggs})",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (mythEggs.availableEggs > 0) projectedEgg.tier.color else DimSlate,
                maxLines = 1
              )
            }
          }
        }
      }

      // Oyster of Concentrate & Ritual Room Card
      val oysterColor = when {
        oysterRitual.savedOysters >= MAX_SAVED_OYSTERS -> SurplusGreen
        oysterRitual.activeWardCharges > 0 -> oysterRitual.activeDefenseTier?.color ?: EmpiricalCyan
        else -> EmpiricalCyan
      }
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
        border = BorderStroke(1.dp, oysterColor.copy(alpha = 0.55f)),
        modifier = Modifier
          .weight(1f)
          .fillMaxSize()
          .testTag("fit_all_ritual_card")
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "RITUAL ROOM",
              fontFamily = CinzelFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              letterSpacing = 1.sp,
              color = oysterColor
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = "${oysterRitual.savedOysters}/$MAX_SAVED_OYSTERS",
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = AlabasterWhite
              )
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(MAX_SAVED_OYSTERS) { idx ->
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .background(
                        color = if (idx < oysterRitual.savedOysters) oysterColor else OutlineBorder,
                        shape = CircleShape
                      )
                  )
                }
              }
            }
            Text(
              text = "Oyster of Concentrate",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 10.sp,
              color = AlabasterWhite.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = if (oysterRitual.activeWardCharges > 0) {
                "${oysterRitual.activeDefenseTier?.label} · ${oysterRitual.activeWardCharges} left"
              } else {
                "No active ward"
              },
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = if (oysterRitual.activeWardCharges > 0) oysterColor else MutedSlate,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "3x = Strongest Def",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = DimSlate
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                forgeViewModel.claimMonthlyOyster()
              },
              enabled = canClaimOyster,
              shape = RoundedCornerShape(8.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = AmberGold,
                contentColor = OnAmberGold,
                disabledContainerColor = SmokedObsidian,
                disabledContentColor = MutedSlate
              ),
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("fit_all_claim_oyster")
            ) {
              Text(
                text = when {
                  oysterRitual.savedOysters >= MAX_SAVED_OYSTERS -> "Bank Full 3/3"
                  canClaimOyster -> "Claim 1st (+1)"
                  else -> "Claimed"
                },
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              listOf(1, 2, 3).forEach { cost ->
                val tier = RitualDefenseTier.forCost(cost)
                val ready = oysterRitual.savedOysters >= cost
                Surface(
                  onClick = {
                    if (ready) {
                      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                      forgeViewModel.performRitualDefense(cost)
                    }
                  },
                  enabled = ready,
                  shape = RoundedCornerShape(7.dp),
                  color = if (ready) tier.color.copy(alpha = 0.2f) else SmokedObsidian,
                  border = BorderStroke(1.dp, if (ready) tier.color else OutlineBorder),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("fit_all_ritual_${cost}x")
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = "${cost}x",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 10.sp,
                      color = if (ready) tier.color else DimSlate
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 3. Active Anvil & Fullscreen Forge Trigger
    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
      border = BorderStroke(1.dp, OutlineBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ANVIL · ${anvilCards.size}/$MAX_ANVIL_CARDS CARDS",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = AmberGold
          )
          Text(
            text = preview?.let { "${it.projectedName} · ${it.projectedVerdict.label}" }
              ?: "Select $MIN_ANVIL_CARDS+ cards in Full Forge to strike.",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 11.sp,
            color = AlabasterWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        if (anvilCards.size >= MIN_ANVIL_CARDS) {
          Button(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              forgeViewModel.strikeAnvil()
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = emberColor, contentColor = ObsidianVoid),
            modifier = Modifier
              .height(48.dp)
              .testTag("fit_all_strike_button")
          ) {
            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Strike", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = onExpandFullForge,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
            modifier = Modifier
              .height(48.dp)
              .testTag("fit_all_open_full_forge")
          ) {
            Icon(Icons.Default.OpenInFull, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Full Forge", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // 4. Related CL Pages Strip (all tucked inside Crucible Ledger)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FitAllNavTile(
        label = "Log ($logEntryCount)",
        icon = Icons.Default.ReceiptLong,
        accent = EmpiricalCyan,
        onClick = onOpenLog,
        modifier = Modifier
          .weight(1f)
          .testTag("fit_all_open_log")
      )
      FitAllNavTile(
        label = "Codex",
        icon = Icons.Default.Book,
        accent = AetherViolet,
        onClick = onOpenCodex,
        modifier = Modifier
          .weight(1f)
          .testTag("fit_all_open_codex")
      )
      FitAllNavTile(
        label = "Web Forge",
        icon = Icons.AutoMirrored.Filled.OpenInNew,
        accent = AmberGold,
        onClick = onOpenWebForging,
        modifier = Modifier
          .weight(1f)
          .testTag("fit_all_open_web_forge")
      )
    }
  }

  lastHatchEvent?.second?.let { hatched ->
    val companion = mythEggs.hatchlings.firstOrNull { it.id == hatched.eggNumber }
      ?: hatchlingForEgg(hatched.eggNumber, hatched.tier, hatched.hatchedDateKey)
    HatchlingRevealDialog(
      hatched = hatched,
      companion = companion,
      onDismiss = { forgeViewModel.clearLastHatchEvent() }
    )
  }
}

@Composable
private fun FitAllNavTile(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = BasaltSurface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = modifier
      .height(48.dp)
      .minimumInteractiveComponentSize()
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 8.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = accent,
        modifier = Modifier.size(15.dp)
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = AlabasterWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
