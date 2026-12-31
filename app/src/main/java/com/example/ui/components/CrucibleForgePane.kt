package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.crucible.ForgeCard
import com.example.data.crucible.ForgeDomain
import com.example.data.crucible.ForgeScar
import com.example.data.crucible.MAX_ANVIL_CARDS
import com.example.data.crucible.MIN_ANVIL_CARDS
import com.example.data.crucible.TOTAL_FORGE_CARDS
import com.example.data.crucible.thermalColorForTemp
import com.example.data.crucible.thermalLabelForTemp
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
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen
import com.example.viewmodel.CrucibleForgeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ConquestSupportTier(
  val name: String,
  val amountLabel: String,
  val description: String,
  val accent: Color
)

private val conquestSupportTiers = listOf(
  ConquestSupportTier(
    name = "First Spark",
    amountLabel = "\$1",
    description = "A little kindness still counts.",
    accent = EmpiricalCyan
  ),
  ConquestSupportTier(
    name = "Scrip of Coffee",
    amountLabel = "\$5",
    description = "A small kindness for another cycle.",
    accent = AmberGold
  ),
  ConquestSupportTier(
    name = "Spare Spark Plug",
    amountLabel = "\$10",
    description = "Keeps the workshop turning.",
    accent = EmpiricalCyan
  ),
  ConquestSupportTier(
    name = "Dopamine Reserve",
    amountLabel = "\$20",
    description = "Helps fund brighter public work.",
    accent = SurplusGreen
  )
)

@Composable
private fun ConquestSupportCard(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  var selectedTier by remember { mutableStateOf<ConquestSupportTier?>(null) }
  var chimeSignCopied by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.42f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("conquest_support_card")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
      Text(
        text = "CONQUEST · SUPPORT THE CAUSE",
        fontFamily = CinzelFontFamily,
        fontSize = 11.sp,
        letterSpacing = 1.1.sp,
        color = AmberGold
      )
      Text(
        text = "The Crucible remains free. Choose a kindness; support never gates cards, forging, or the Ledger.",
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 12.sp,
        color = AlabasterWhite
      )

      conquestSupportTiers.forEach { tier ->
        val selected = selectedTier == tier
        Surface(
          onClick = { selectedTier = tier },
          shape = RoundedCornerShape(9.dp),
          color = if (selected) tier.accent.copy(alpha = 0.16f) else SmokedObsidian,
          border = BorderStroke(
            1.dp,
            if (selected) tier.accent else OutlineBorder
          ),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("conquest_support_${tier.amountLabel}")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = tier.name,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = AlabasterWhite
              )
              Text(
                text = tier.description,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = MutedSlate
              )
            }
            Text(
              text = tier.amountLabel,
              fontFamily = CinzelFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = tier.accent
            )
          }
        }
      }

      selectedTier?.let { tier ->
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(SmokedObsidian, RoundedCornerShape(7.dp))
            .padding(9.dp),
          verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
          Text(
            text = "${tier.amountLabel} selected · ChimeSign: \$Omnisteer",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = tier.accent
          )
          Text(
            text = "Open Chime and use Pay Anyone to send your chosen amount. This app does not verify payments.",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 10.sp,
            color = MutedSlate
          )
          Surface(
            onClick = {
              val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
              clipboard.setPrimaryClip(ClipData.newPlainText("ChimeSign", "\$Omnisteer"))
              chimeSignCopied = true
            },
            shape = RoundedCornerShape(7.dp),
            color = tier.accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, tier.accent.copy(alpha = 0.55f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("copy_conquest_chime_sign")
          ) {
            Text(
              text = if (chimeSignCopied) "Copied ChimeSign" else "Copy ChimeSign",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = tier.accent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            )
          }
        }
      }

      Text(
        text = "Optional support. No tax-deductibility is promised.",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 9.sp,
        color = DimSlate
      )
    }
  }
}

@Composable
fun CrucibleForgePane(
  viewModel: CrucibleForgeViewModel,
  onLogScarToFaundesk: (ForgeScar) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current

  val archive by viewModel.archive.collectAsState()
  val anvilCards by viewModel.anvilCards.collectAsState()
  val dealtHand by viewModel.dealtHand.collectAsState()
  val domainFilter by viewModel.domainFilter.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val vaultMode by viewModel.vaultMode.collectAsState()
  val audioMuted by viewModel.audioMuted.collectAsState()
  val preview by viewModel.forgePreview.collectAsState()
  val lastStrikeEvent by viewModel.lastStrikeEvent.collectAsState()
  val mythEggs by viewModel.mythEggs.collectAsState()
  val projectedEgg by viewModel.projectedEgg.collectAsState()
  val canClaimDailyEgg by viewModel.canClaimDailyEgg.collectAsState()
  val lastHatchEvent by viewModel.lastHatchEvent.collectAsState()
  var showFomercial by remember { mutableStateOf(false) }

  val anvilIds by remember(anvilCards) {
    derivedStateOf { anvilCards.mapTo(mutableSetOf()) { it.id } }
  }

  val displayedVaultCards by remember(vaultMode, dealtHand, domainFilter, searchQuery) {
    derivedStateOf {
      if (vaultMode == 0) dealtHand
      else viewModel.filteredVaultCards(domainFilter, searchQuery).take(60)
    }
  }
  val totalVaultMatches by remember(vaultMode, domainFilter, searchQuery) {
    derivedStateOf {
      if (vaultMode == 0) dealtHand.size
      else viewModel.filteredVaultCards(domainFilter, searchQuery).size
    }
  }

  val emberColor = thermalColorForTemp(archive.temperatureC)
  val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

  Box(modifier = modifier.fillMaxSize()) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("crucible_forge_pane"),
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // 1. Living Blackened Anvil Card
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF070606)),
        border = BorderStroke(1.dp, emberColor.copy(alpha = 0.55f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("living_anvil_card")
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(214.dp)
        ) {
          CrucibleAnvilCanvas(
            temperatureC = archive.temperatureC,
            ratePercent = archive.currentRatePercent,
            activeCardCount = anvilCards.size,
            domainVeinTotals = archive.domainVeinTotals,
            scarCount = archive.scars.size,
            lastStrikeEvent = lastStrikeEvent,
            modifier = Modifier.fillMaxSize()
          )

          // Top bar inside anvil: Title + Mute
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter)
              .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "THE LIVING ARCHIVE",
                fontFamily = CinzelFontFamily,
                fontSize = 12.sp,
                letterSpacing = 1.6.sp,
                color = emberColor
              )
              Text(
                text = "${thermalLabelForTemp(archive.temperatureC)} · $TOTAL_FORGE_CARDS SHARDS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = MutedSlate
              )
            }
            IconButton(
              onClick = { viewModel.toggleAudioMuted() },
              modifier = Modifier.testTag("forge_audio_toggle")
            ) {
              Icon(
                imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (audioMuted) "Unmute anvil chimes" else "Mute anvil chimes",
                tint = if (audioMuted) DimSlate else emberColor,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          // Center live temperature + rate readout
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
          ) {
            Text(
              text = "${archive.temperatureC}°C",
              fontFamily = CinzelFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 30.sp,
              color = AlabasterWhite
            )
            Text(
              text = "CAP RATE ${String.format(Locale.US, "%.1f", archive.currentRatePercent)}%  ·  ${archive.scars.size} SCARS",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              letterSpacing = 0.8.sp,
              color = emberColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            val veinSign = if (archive.totalFundVeinsMillions >= 0) "+" else ""
            Text(
              text = "VEINS $veinSign${String.format(Locale.US, "%.1f", archive.totalFundVeinsMillions)}M  ·  ON ANVIL ${anvilCards.size}/$MAX_ANVIL_CARDS",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = MutedSlate
            )
          }

          // Bottom poetic subtitle
          Text(
            text = "Every mark is irreversible. Every scar shifts the heat.",
            fontFamily = CormorantGaramondFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            color = AlabasterWhite.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 10.dp, start = 16.dp, end = 16.dp)
          )
        }
      }
    }

    // 1b. Daily Myth Egg Tracker (began 10/31, 3 starter eggs, streak-loss value decay)
    item {
      MythEggTrackerCard(
        eggState = mythEggs,
        projectedEgg = projectedEgg,
        forgeTempC = archive.temperatureC,
        canClaimToday = canClaimDailyEgg,
        lastHatchEvent = lastHatchEvent,
        onClaimDaily = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          viewModel.claimDailyMythEgg()
        },
        onHatchEgg = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          viewModel.hatchMythEgg()
        },
        onLockGuess = { tier ->
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          viewModel.lockDailyGuess(tier)
        },
        onOpenFomercial = { showFomercial = true },
        onDismissHatchEvent = { viewModel.clearLastHatchEvent() }
      )
    }

    // 1c. Optional Conquest support panel; core Forge remains unrestricted.
    item {
      ConquestSupportCard()
    }

    // 2. Last Strike Toast Banner (Irreversible confirmation)
    item {
      AnimatedVisibility(visible = lastStrikeEvent != null) {
        val scar = lastStrikeEvent?.second
        if (scar != null) {
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
            border = BorderStroke(1.dp, scar.verdict.color.copy(alpha = 0.7f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("last_strike_banner")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${scar.scarCode} BURNED · ${scar.verdict.label}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = scar.verdict.color
                )
                Text(
                  text = "${scar.alloyName} (${scar.tempBeforeC}°C → ${scar.tempAfterC}°C)",
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 12.sp,
                  color = AlabasterWhite
                )
              }
              IconButton(onClick = { viewModel.clearLastStrikeEvent() }) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Dismiss strike notice",
                  tint = MutedSlate,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
        }
      }
    }

    // 3. Active Anvil Tray & Strike Control
    item {
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
        border = BorderStroke(1.dp, if (preview != null) preview!!.projectedVerdict.color.copy(alpha = 0.5f) else OutlineBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "ANVIL TRAY (${anvilCards.size}/$MAX_ANVIL_CARDS)",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              letterSpacing = 1.sp,
              color = AmberGold
            )
            if (anvilCards.isNotEmpty()) {
              Surface(
                onClick = { viewModel.clearAnvil() },
                shape = RoundedCornerShape(6.dp),
                color = SmokedObsidian,
                modifier = Modifier.minimumInteractiveComponentSize()
              ) {
                Text(
                  text = "Clear",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = MutedSlate,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }

          if (anvilCards.isEmpty()) {
            Text(
              text = "Select $MIN_ANVIL_CARDS to $MAX_ANVIL_CARDS shards below. Two sing; three braid; five to twelve reshape the metal.",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              color = MutedSlate
            )
          } else {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              anvilCards.forEach { card ->
                Surface(
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.toggleCardOnAnvil(card)
                  },
                  shape = RoundedCornerShape(8.dp),
                  color = card.domain.veinColor.copy(alpha = 0.16f),
                  border = BorderStroke(1.dp, card.domain.veinColor.copy(alpha = 0.7f)),
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = "${card.code} ${card.form}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = AlabasterWhite
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.Default.Close,
                      contentDescription = "Remove ${card.title}",
                      tint = card.domain.veinColor,
                      modifier = Modifier.size(12.dp)
                    )
                  }
                }
              }
            }
          }

          // Live Alloy Preview before irreversible strike
          preview?.let { p ->
            val rSign = if (p.rateDelta >= 0) "+" else ""
            val fSign = if (p.projectedFundDelta >= 0) "+" else ""
            val hSign = if (p.heatDeltaC >= 0) "+" else ""
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(SmokedObsidian, RoundedCornerShape(8.dp))
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = p.projectedName,
                  fontFamily = CinzelFontFamily,
                  fontSize = 13.sp,
                  color = AlabasterWhite,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                  shape = RoundedCornerShape(5.dp),
                  color = p.projectedVerdict.color.copy(alpha = 0.16f),
                  border = BorderStroke(1.dp, p.projectedVerdict.color.copy(alpha = 0.7f))
                ) {
                  Text(
                    text = p.projectedVerdict.label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = p.projectedVerdict.color,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text(
                text = "${p.tier.label} · ${p.tier.flavor}",
                fontFamily = CormorantGaramondFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                color = MutedSlate
              )
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                  text = "Temp $hSign${p.heatDeltaC}°C → ${p.projectedHeatAfterC}°C",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = thermalColorForTemp(p.projectedHeatAfterC)
                )
                Text(
                  text = "Rate $rSign${fmt1(p.rateDelta)}% (${fmt1(p.projectedRatePercent)}%)",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = EmpiricalCyan
                )
                Text(
                  text = "Vein $fSign${fmt1(p.projectedFundDelta)}M",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = if (p.projectedFundDelta >= 0) SurplusGreen else DeficitRed
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.dealFreshHand() },
              border = BorderStroke(1.dp, OutlineBorder),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("forge_deal_button")
            ) {
              Icon(
                imageVector = Icons.Default.Casino,
                contentDescription = "Deal 9 starter shards",
                tint = EmpiricalCyan,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Deal 9",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                color = EmpiricalCyan
              )
            }

            Button(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.strikeAnvil()
              },
              enabled = preview != null,
              colors = ButtonDefaults.buttonColors(
                containerColor = if (preview != null) emberColor else SmokedObsidian,
                contentColor = OnAmberGold,
                disabledContainerColor = SmokedObsidian,
                disabledContentColor = DimSlate
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("strike_anvil_button")
            ) {
              Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = "Strike the anvil irreversibly",
                modifier = Modifier.size(17.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (preview != null) "Strike & Burn Scar" else "Lay $MIN_ANVIL_CARDS+ Shards",
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1
              )
            }
          }
        }
      }
    }

    // 4. 1,680-Card Shard Vault Controls
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Hand (${dealtHand.size})", "Vault ($TOTAL_FORGE_CARDS)").forEachIndexed { idx, label ->
              val active = vaultMode == idx
              Surface(
                onClick = { viewModel.setVaultMode(idx) },
                shape = RoundedCornerShape(12.dp),
                color = if (active) AmberGold.copy(alpha = 0.18f) else BasaltSurface,
                border = BorderStroke(1.dp, if (active) AmberGold else OutlineBorder),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("forge_vault_mode_$idx")
              ) {
                Text(
                  text = label,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = if (active) AmberGold else MutedSlate,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
              }
            }
          }

          if (vaultMode == 1) {
            Text(
              text = "${displayedVaultCards.size}/$totalVaultMatches",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = DimSlate
            )
          }
        }

        if (vaultMode == 1) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::setSearchQuery,
            placeholder = { Text("Search $TOTAL_FORGE_CARDS shards (#0412, Audit, Transit…)", fontSize = 12.sp, color = MutedSlate) },
            leadingIcon = {
              Icon(Icons.Default.Search, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(16.dp))
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = AmberGold,
              unfocusedBorderColor = OutlineBorder,
              focusedTextColor = AlabasterWhite,
              unfocusedTextColor = AlabasterWhite,
              focusedContainerColor = BasaltSurface,
              unfocusedContainerColor = BasaltSurface
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("forge_search_input")
          )
        }

        // Domain filter chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            onClick = { viewModel.setDomainFilter(null) },
            shape = RoundedCornerShape(10.dp),
            color = if (domainFilter == null) EmpiricalCyan.copy(alpha = 0.16f) else BasaltSurface,
            border = BorderStroke(1.dp, if (domainFilter == null) EmpiricalCyan else OutlineBorder),
            modifier = Modifier.minimumInteractiveComponentSize()
          ) {
            Text(
              text = "All",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = if (domainFilter == null) EmpiricalCyan else MutedSlate,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
          ForgeDomain.entries.forEach { domain ->
            val active = domainFilter == domain
            Surface(
              onClick = { viewModel.setDomainFilter(domain) },
              shape = RoundedCornerShape(10.dp),
              color = if (active) domain.veinColor.copy(alpha = 0.18f) else BasaltSurface,
              border = BorderStroke(1.dp, if (active) domain.veinColor else OutlineBorder),
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Text(
                text = domain.label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (active) domain.veinColor else MutedSlate,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          }
        }
      }
    }

    // 5. Shard Cards (2-column compact rows for fast browsing)
    val paired = displayedVaultCards.chunked(2)
    items(paired, key = { pair -> pair.joinToString("-") { it.id.toString() } }) { rowCards ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        rowCards.forEach { card ->
          ForgeShardCard(
            card = card,
            selected = card.id in anvilIds,
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.toggleCardOnAnvil(card)
            },
            modifier = Modifier.weight(1f)
          )
        }
        if (rowCards.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }

    // 6. Permanent Scar Archive Header
    item {
      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(color = emberColor.copy(alpha = 0.3f))
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Irreversible record",
            tint = emberColor,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "PERMANENT SCARS (${archive.scars.size})",
            fontFamily = CinzelFontFamily,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            color = AmberGold
          )
        }
        Text(
          text = "IRREVERSIBLE",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.sp,
          color = DimSlate
        )
      }
    }

    if (archive.scars.isEmpty()) {
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(BasaltSurface, RoundedCornerShape(10.dp))
            .padding(14.dp)
        ) {
          Text(
            text = "The metal is unmarked. Strike your first combination above to burn an irreversible scar into the archive.",
            fontFamily = CormorantGaramondFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 15.sp,
            color = MutedSlate
          )
        }
      }
    } else {
      items(archive.scars, key = { it.scarCode }) { scar ->
        PermanentScarCard(
          scar = scar,
          dateLabel = dateFmt.format(Date(scar.forgedAtMs)),
          onShare = {
            val send = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, "${scar.scarCode} · ${scar.alloyName}")
              putExtra(Intent.EXTRA_TEXT, viewModel.buildScarShareText(scar))
            }
            context.startActivity(Intent.createChooser(send, "Share Crucible Scar"))
          },
          onLogToFaundesk = { onLogScarToFaundesk(scar) }
        )
      }
    }
  }

  if (showFomercial) {
    ForgeFomercialOverlay(
      onDismiss = { showFomercial = false },
      modifier = Modifier.fillMaxSize()
    )
  }
  }
}

@Composable
private fun ForgeShardCard(
  card: ForgeCard,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val border = if (selected) card.domain.veinColor else OutlineBorder
  val bg = if (selected) card.domain.veinColor.copy(alpha = 0.14f) else BasaltSurface
  val rSign = if (card.rateShift >= 0) "+" else ""
  val fSign = if (card.fundDeltaMillions >= 0) "+" else ""
  val hSign = if (card.heatDeltaC >= 0) "+" else ""

  Card(
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = bg),
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag("forge_shard_${card.id}")
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(card.domain.veinColor)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = card.code,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = card.domain.veinColor
          )
        }
        Icon(
          imageVector = if (selected) Icons.Default.Close else Icons.Default.Add,
          contentDescription = if (selected) "Remove shard" else "Add shard to anvil",
          tint = if (selected) card.domain.veinColor else DimSlate,
          modifier = Modifier.size(13.dp)
        )
      }

      Text(
        text = card.title,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        color = AlabasterWhite,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      Text(
        text = card.epigram,
        fontFamily = CormorantGaramondFontFamily,
        fontStyle = FontStyle.Italic,
        fontSize = 11.5.sp,
        lineHeight = 13.5.sp,
        color = MutedSlate,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "$rSign${fmt1(card.rateShift)}%",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.sp,
          color = EmpiricalCyan
        )
        Text(
          text = "$fSign${fmt1(card.fundDeltaMillions)}M",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.sp,
          color = if (card.fundDeltaMillions >= 0) SurplusGreen else DeficitRed
        )
        Text(
          text = "$hSign${card.heatDeltaC}°",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.sp,
          color = if (card.heatDeltaC <= 0) SurplusGreen else AmberGold
        )
      }
    }
  }
}

@Composable
private fun PermanentScarCard(
  scar: ForgeScar,
  dateLabel: String,
  onShare: () -> Unit,
  onLogToFaundesk: () -> Unit
) {
  val rSign = if (scar.rateDeltaApplied >= 0) "+" else ""
  val fSign = if (scar.fundDeltaMillions >= 0) "+" else ""

  Card(
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
    border = BorderStroke(1.dp, scar.verdict.color.copy(alpha = 0.45f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("scar_card_${scar.scarCode}")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = scar.scarCode,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = AmberGold
          )
          Surface(
            shape = RoundedCornerShape(4.dp),
            color = scar.verdict.color.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, scar.verdict.color.copy(alpha = 0.6f))
          ) {
            Text(
              text = scar.verdict.label,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 9.sp,
              color = scar.verdict.color,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
          }
          Text(
            text = dateLabel,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = DimSlate
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onLogToFaundesk) {
            Icon(
              imageVector = Icons.Default.ReceiptLong,
              contentDescription = "Log scar to Faundesk",
              tint = AmberGold,
              modifier = Modifier.size(16.dp)
            )
          }
          IconButton(onClick = onShare) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "Share scar ${scar.scarCode}",
              tint = EmpiricalCyan,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }

      Text(
        text = "${scar.alloyName} · ${scar.cardIds.size} shards",
        fontFamily = CinzelFontFamily,
        fontSize = 13.sp,
        color = AlabasterWhite
      )

      Text(
        text = scar.inscription,
        fontFamily = CormorantGaramondFontFamily,
        fontStyle = FontStyle.Italic,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = MutedSlate
      )

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "${scar.tempBeforeC}° → ${scar.tempAfterC}°C",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 10.sp,
          color = thermalColorForTemp(scar.tempAfterC)
        )
        Text(
          text = "Rate ${fmt1(scar.rateAfterPercent)}% ($rSign${fmt1(scar.rateDeltaApplied)}%)",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 10.sp,
          color = EmpiricalCyan
        )
        Text(
          text = "Vein $fSign${fmt1(scar.fundDeltaMillions)}M",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 10.sp,
          color = if (scar.fundDeltaMillions >= 0) SurplusGreen else DeficitRed
        )
      }

      Text(
        text = scar.cardTitles.joinToString(" · "),
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 10.sp,
        color = DimSlate,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)
