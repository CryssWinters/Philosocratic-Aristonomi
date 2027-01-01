package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.crucible.HatchedMythEgg
import com.example.data.crucible.MythEggState
import com.example.data.crucible.MythEggTier
import com.example.data.crucible.ProjectedMythEgg
import com.example.data.crucible.activeHatchling
import com.example.data.crucible.evaluateProjectedOffsetDay
import com.example.data.crucible.formatBeganShort
import com.example.data.crucible.hatchlingXpFraction
import com.example.data.crucible.offsetDateKey
import com.example.data.crucible.todayDateKey
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen

@Composable
fun MythEggTrackerCard(
  eggState: MythEggState,
  projectedEgg: ProjectedMythEgg,
  forgeTempC: Int,
  canClaimToday: Boolean,
  lastHatchEvent: Pair<Long, HatchedMythEgg>?,
  onClaimDaily: () -> Unit,
  onHatchEgg: () -> Unit,
  onLockGuess: (MythEggTier) -> Unit,
  onOpenFomercial: () -> Unit,
  onDismissHatchEvent: () -> Unit,
  onSelectHatchling: (Int) -> Unit = {},
  modifier: Modifier = Modifier
) {
  var showChronicle by remember { mutableStateOf(false) }
  var showOracle by remember { mutableStateOf(false) }
  var forecastOffset by remember { mutableIntStateOf(0) }
  var assumeStreak by remember { mutableStateOf(true) }

  val todayKey = remember { todayDateKey() }
  val activeGuess = if (eggState.guessedDateKey == todayKey) eggState.guessedTier else null
  val forecastEgg = remember(eggState, forecastOffset, assumeStreak, forgeTempC) {
    evaluateProjectedOffsetDay(eggState, todayKey, forecastOffset, assumeStreak, forgeTempC)
  }

  val tierColor = projectedEgg.tier.color
  val beganLabel = formatBeganShort(eggState.beganDateKey)

  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, tierColor.copy(alpha = 0.55f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("myth_egg_tracker_card")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      // Header row with glowing egg glyph + began 10/31 badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          SpottedMythEggGlyph(
            spotColor = tierColor,
            crackLevel = (projectedEgg.effectiveMissedDays).coerceAtMost(5),
            modifier = Modifier.size(38.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "MYTH EGGS",
              fontFamily = CinzelFontFamily,
              fontSize = 13.sp,
              letterSpacing = 1.sp,
              color = AmberGold
            )
            Text(
              text = "BEGAN $beganLabel · DAY ${projectedEgg.daysSinceBegan} · ${eggState.availableEggs} READY",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = MutedSlate
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          Surface(
            onClick = onOpenFomercial,
            shape = RoundedCornerShape(6.dp),
            color = AetherViolet.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, AetherViolet.copy(alpha = 0.7f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("open_fomercial_chip")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
              Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play origin montage fomercial",
                tint = AetherViolet,
                modifier = Modifier.size(11.dp)
              )
              Spacer(modifier = Modifier.width(2.dp))
              Text(
                text = "REEL",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = AetherViolet
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = tierColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.65f))
          ) {
            Text(
              text = projectedEgg.tier.label.uppercase(),
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = tierColor,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
          }
        }
      }

      // Live streak & decay stats strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(SmokedObsidian, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        StatTiny("EGGS", "${eggState.availableEggs}", AmberGold)
        StatTiny("STREAK", "${eggState.currentStreakDays}d", SurplusGreen)
        StatTiny(
          "MISSED",
          if (projectedEgg.effectiveMissedDays > 0) "-${projectedEgg.effectiveMissedDays}d" else "0d",
          if (projectedEgg.effectiveMissedDays > 0) DeficitRed else MutedSlate
        )
        StatTiny("VALUE", "${projectedEgg.valueScore}", tierColor)
      }

      // Integrity meter showing how streak losses reduce egg value
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Shell Integrity · ${projectedEgg.integrityPercent}%",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = AlabasterWhite
          )
          Text(
            text = if (projectedEgg.effectiveMissedDays > 0) {
              "Streak loss lowers hatch value"
            } else {
              "Claim daily to climb toward Solar Mythic"
            },
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 10.sp,
            color = if (projectedEgg.effectiveMissedDays > 0) DeficitRed else MutedSlate
          )
        }
        LinearProgressIndicator(
          progress = { (projectedEgg.integrityPercent / 100f).coerceIn(0f, 1f) },
          color = tierColor,
          trackColor = SmokedObsidian,
          modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(4.dp))
        )
      }

      // Action buttons: Claim Daily Egg & Hatch Egg
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = onClaimDaily,
          enabled = canClaimToday,
          border = BorderStroke(1.dp, if (canClaimToday) AmberGold else OutlineBorder),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("claim_daily_egg_button")
        ) {
          if (!canClaimToday) {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = "Daily egg already claimed",
              tint = SurplusGreen,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
          }
          Text(
            text = if (canClaimToday) "Claim Daily +1" else "Claimed Today",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = if (canClaimToday) AmberGold else MutedSlate,
            maxLines = 1
          )
        }

        Button(
          onClick = onHatchEgg,
          enabled = eggState.availableEggs > 0,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (eggState.availableEggs > 0) tierColor else SmokedObsidian,
            contentColor = OnAmberGold,
            disabledContainerColor = SmokedObsidian,
            disabledContentColor = DimSlate
          ),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("hatch_myth_egg_button")
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "Hatch a Myth Egg",
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = if (eggState.availableEggs > 0) "Hatch (${eggState.availableEggs})" else "No Eggs",
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            maxLines = 1
          )
        }
      }

      // Guess Today's Hatch Oracle + Any-Day Forecast toggle
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { showOracle = !showOracle }
          .background(SmokedObsidian, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp, vertical = 7.dp)
          .testTag("toggle_oracle_panel"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (activeGuess != null) {
            "GUESS: ${activeGuess.label.uppercase()} · ${eggState.oraclePoints} ORACLE PTS"
          } else {
            "GUESS TODAY'S HATCH (+250) · FORECAST DAY"
          },
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.5.sp,
          color = if (activeGuess != null) activeGuess.color else AetherViolet,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Icon(
          imageVector = if (showOracle) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = "Toggle hatch guess and forecast",
          tint = AetherViolet,
          modifier = Modifier.size(16.dp)
        )
      }

      AnimatedVisibility(visible = showOracle) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(SmokedObsidian, RoundedCornerShape(8.dp))
            .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "CALL TODAY'S RESULT (${eggState.exactGuesses}/${eggState.totalGuesses} exact):",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            color = MutedSlate
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            MythEggTier.entries.forEach { tier ->
              val picked = activeGuess == tier
              Surface(
                onClick = { onLockGuess(tier) },
                shape = RoundedCornerShape(8.dp),
                color = if (picked) tier.color.copy(alpha = 0.22f) else BasaltSurface,
                border = BorderStroke(1.dp, if (picked) tier.color else OutlineBorder),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("oracle_guess_${tier.name.lowercase()}")
              ) {
                Text(
                  text = tier.label,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = if (picked) tier.color else MutedSlate,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
              }
            }
          }

          // Any-day result forecast stepper
          val targetLabel = if (forecastOffset == 0) "Today" else formatBeganShort(offsetDateKey(todayKey, forecastOffset)) + " (+${forecastOffset}d)"
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { if (forecastOffset > 0) forecastOffset -= 1 },
                enabled = forecastOffset > 0
              ) {
                Icon(Icons.Default.Remove, contentDescription = "Previous day", tint = EmpiricalCyan, modifier = Modifier.size(16.dp))
              }
              Text(
                text = targetLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = AlabasterWhite
              )
              IconButton(
                onClick = { if (forecastOffset < 14) forecastOffset += 1 },
                enabled = forecastOffset < 14
              ) {
                Icon(Icons.Default.Add, contentDescription = "Next day", tint = EmpiricalCyan, modifier = Modifier.size(16.dp))
              }
            }

            Surface(
              onClick = { assumeStreak = !assumeStreak },
              shape = RoundedCornerShape(6.dp),
              color = if (assumeStreak) SurplusGreen.copy(alpha = 0.16f) else DeficitRed.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, if (assumeStreak) SurplusGreen else DeficitRed),
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Text(
                text = if (assumeStreak) "Keep Streak" else "If Missed",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.5.sp,
                color = if (assumeStreak) SurplusGreen else DeficitRed,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }

          Text(
            text = "Forecast: ${forecastEgg.tier.label} · ${forecastEgg.integrityPercent}% · ${forecastEgg.valueScore} pts (-${forecastEgg.effectiveMissedDays}d missed)",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 11.sp,
            color = forecastEgg.tier.color
          )
        }
      }

      // Celebratory / solemn multi-loot hatch result reveal
      AnimatedVisibility(visible = lastHatchEvent != null) {
        val h = lastHatchEvent?.second
        if (h != null) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = h.tier.color.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, h.tier.color.copy(alpha = 0.7f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("last_hatch_banner")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "EGG #${h.eggNumber} → ${h.tier.label.uppercase()} (${h.valueScore} pts)",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = h.tier.color
                )
                if (h.oracleOutcome != null) {
                  Text(
                    text = h.oracleOutcome,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    color = if (h.oracleBonusPoints >= 250) EmpiricalCyan else if (h.oracleBonusPoints > 0) AmberGold else DeficitRed
                  )
                }
                Text(
                  text = "Cards: ${h.shardAwardedCode} ${h.shardAwardedTitle}" +
                    if (h.extraShardLabels.isNotEmpty()) " + ${h.extraShardLabels.joinToString(", ")}" else "",
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 11.sp,
                  color = AlabasterWhite,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Relic: ${h.relicName} · ${h.thermalEssenceLabel} · +${String.format(java.util.Locale.US, "%.1f", h.veinBonusMillions)}M vein",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 9.5.sp,
                  color = AmberGold,
                  maxLines = 2
                )
                Text(
                  text = h.note,
                  fontFamily = CormorantGaramondFontFamily,
                  fontStyle = FontStyle.Italic,
                  fontSize = 12.sp,
                  color = MutedSlate
                )
              }
              IconButton(onClick = onDismissHatchEvent) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Dismiss hatch result",
                  tint = MutedSlate,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
        }
      }

      // Active Hatchling Companion & Saved Progress Roster
      val activeCompanion = eggState.activeHatchling()
      if (activeCompanion != null) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = SmokedObsidian,
          border = BorderStroke(1.dp, activeCompanion.tier.color.copy(alpha = 0.52f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("hatchling_companion_panel")
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              HatchlingCompanionGlyph(
                tier = activeCompanion.tier,
                stage = activeCompanion.stage,
                animateBounce = true,
                modifier = Modifier.size(54.dp)
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    text = activeCompanion.name,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AlabasterWhite
                  )
                  Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = activeCompanion.tier.color.copy(alpha = 0.2f)
                  ) {
                    Text(
                      text = activeCompanion.stage.label.uppercase(),
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 8.sp,
                      fontWeight = FontWeight.Bold,
                      color = activeCompanion.tier.color,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                  }
                }
                Text(
                  text = "${activeCompanion.species} · ${activeCompanion.xp} XP saved",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 9.sp,
                  color = MutedSlate
                )
                LinearProgressIndicator(
                  progress = { hatchlingXpFraction(activeCompanion.xp) },
                  color = activeCompanion.tier.color,
                  trackColor = BasaltSurface,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp))
                )
                Text(
                  text = "Scars: ${activeCompanion.scarsWitnessed}  ·  Claims: ${activeCompanion.eggsClaimedTogether}  ·  Rituals: ${activeCompanion.ritualsBlessed}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 8.5.sp,
                  color = SurplusGreen
                )
              }
            }

            if (eggState.hatchlings.size > 1) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                eggState.hatchlings.forEach { companion ->
                  val selected = companion.id == activeCompanion.id
                  Surface(
                    onClick = { onSelectHatchling(companion.id) },
                    shape = RoundedCornerShape(7.dp),
                    color = if (selected) companion.tier.color.copy(alpha = 0.2f) else BasaltSurface,
                    border = BorderStroke(1.dp, if (selected) companion.tier.color else OutlineBorder),
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("select_hatchling_${companion.id}")
                  ) {
                    Text(
                      text = "${companion.name} · ${companion.xp}XP",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 9.sp,
                      color = if (selected) companion.tier.color else MutedSlate,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Expandable Hatch Chronicle
      if (eggState.hatchedEggs.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { showChronicle = !showChronicle }
            .padding(top = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "HATCH CHRONICLE (${eggState.hatchedEggs.size})",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = EmpiricalCyan
          )
          Icon(
            imageVector = if (showChronicle) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (showChronicle) "Hide hatch chronicle" else "Show hatch chronicle",
            tint = EmpiricalCyan,
            modifier = Modifier.size(16.dp)
          )
        }

        AnimatedVisibility(visible = showChronicle) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            eggState.hatchedEggs.take(8).forEach { h ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(SmokedObsidian, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                  val cardCount = 1 + h.extraShardLabels.size
                  Text(
                    text = "#${h.eggNumber} ${h.tier.label} · $cardCount card${if (cardCount > 1) "s" else ""}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = h.tier.color
                  )
                  Text(
                    text = "${h.relicName} · ${h.shardAwardedCode} ${h.shardAwardedTitle}",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 11.sp,
                    color = AlabasterWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  if (h.oracleOutcome != null) {
                    Text(
                      text = h.oracleOutcome,
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 9.sp,
                      color = if (h.oracleBonusPoints >= 250) EmpiricalCyan else if (h.oracleBonusPoints > 0) AmberGold else DimSlate
                    )
                  }
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "${h.valueScore} pts",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = AmberGold
                  )
                  Text(
                    text = "${h.integrityPercent}% · -${h.missedDaysAtHatch}d",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = DimSlate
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
private fun StatTiny(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      color = color
    )
    Text(
      text = label,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 8.5.sp,
      color = DimSlate
    )
  }
}

@Composable
private fun MythEggGlyph(
  glowColor: Color,
  crackLevel: Int,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Soft radial aura
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(glowColor.copy(alpha = 0.45f), Color.Transparent),
        center = Offset(cx, cy),
        radius = w * 0.56f
      ),
      radius = w * 0.56f,
      center = Offset(cx, cy)
    )

    // Egg silhouette
    drawOval(
      brush = Brush.verticalGradient(
        colors = listOf(
          glowColor.copy(alpha = 0.92f),
          glowColor.copy(alpha = 0.35f),
          Color(0xFF1A1513)
        )
      ),
      topLeft = Offset(w * 0.19f, h * 0.1f),
      size = Size(w * 0.62f, h * 0.8f)
    )
    drawOval(
      color = glowColor,
      topLeft = Offset(w * 0.19f, h * 0.1f),
      size = Size(w * 0.62f, h * 0.8f),
      style = Stroke(width = 1.4.dp.toPx())
    )

    // Specular highlight
    drawOval(
      color = Color.White.copy(alpha = 0.35f),
      topLeft = Offset(w * 0.31f, h * 0.22f),
      size = Size(w * 0.14f, h * 0.22f)
    )

    // Visible hairline cracks when missed streak days accrue
    if (crackLevel > 0) {
      val crackPath = Path().apply {
        moveTo(cx - w * 0.08f, h * 0.32f)
        lineTo(cx + w * 0.06f, h * 0.48f)
        lineTo(cx - w * 0.05f, h * 0.64f)
        if (crackLevel >= 3) {
          lineTo(cx + w * 0.1f, h * 0.78f)
        }
      }
      drawPath(
        path = crackPath,
        color = Color(0xFF0A0808),
        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
      )
    }
  }
}
