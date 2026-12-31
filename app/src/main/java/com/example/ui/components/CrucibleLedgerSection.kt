package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameRun
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen
import com.example.viewmodel.CrucibleLedgerEntry
import java.text.SimpleDateFormat
import java.util.Locale

private fun shareLedgerText(context: Context, subject: String, body: String) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, body)
  }
  context.startActivity(Intent.createChooser(sendIntent, "Share Crucible Ledger"))
}

@Composable
fun CrucibleLedgerSection(
  sessionEntries: List<CrucibleLedgerEntry>,
  pastRuns: List<GameRun>,
  isSignedIn: Boolean,
  onRequestSignIn: () -> Unit,
  onBroadcastRun: (GameRun) -> Unit,
  onOpenCrucibleForging: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Live, 1: Saved
  val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, OutlineBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("crucible_ledger_card")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
        ) {
          Icon(
            imageVector = Icons.Default.ReceiptLong,
            contentDescription = null,
            tint = AmberGold,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "CRUCIBLE LEDGER",
            fontFamily = CinzelFontFamily,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            color = AmberGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Surface(
            onClick = onOpenCrucibleForging,
            shape = RoundedCornerShape(8.dp),
            color = SmokedObsidian,
            border = BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.65f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("crucible_forging_button")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
              Text(
                text = "Crucible Forging",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 10.sp,
                color = EmpiricalCyan,
                maxLines = 1
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open ehfudgeo.ai.studio",
                tint = EmpiricalCyan,
                modifier = Modifier.size(12.dp)
              )
            }
          }

          if (selectedTab == 0 && sessionEntries.isNotEmpty()) {
            IconButton(
              onClick = {
                val lines = sessionEntries.take(12).joinToString("\n") { e ->
                  val sign = if (e.treasuryDelta > 0) "+" else ""
                  val delta = if (e.treasuryDelta != 0.0) {
                    " (${sign}${String.format(Locale.US, "%.1f", e.treasuryDelta)}M)"
                  } else ""
                  "C${e.tick} · ${e.label}$delta → ${String.format(Locale.US, "%.1f", e.treasuryAfter)}M @ ${String.format(Locale.US, "%.1f", e.ratePercent)}%"
                }
                shareLedgerText(
                  context = context,
                  subject = "Crucible Ledger Snapshot",
                  body = "Crucible Ledger\n\n$lines"
                )
              },
              modifier = Modifier.size(48.dp).testTag("share_live_ledger_button")
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share live Crucible Ledger",
                tint = EmpiricalCyan,
                modifier = Modifier.size(17.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Live / Saved switch pills
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val tabs = listOf("Live (${sessionEntries.size})", "Saved (${pastRuns.size})")
        tabs.forEachIndexed { index, label ->
          val active = selectedTab == index
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (active) AmberGold.copy(alpha = 0.18f) else SmokedObsidian,
            border = BorderStroke(1.dp, if (active) AmberGold else OutlineBorder),
            onClick = { selectedTab = index },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag(if (index == 0) "ledger_tab_live" else "ledger_tab_saved")
          ) {
            Text(
              text = label,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = if (active) AmberGold else MutedSlate,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (selectedTab == 0) {
        if (sessionEntries.isEmpty()) {
          Text(
            text = "Start the simulation to log cycle checkpoints, rate shifts, and fund allocations.",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate,
            modifier = Modifier
              .fillMaxWidth()
              .background(SmokedObsidian, RoundedCornerShape(8.dp))
              .padding(12.dp)
          )
        } else {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(SmokedObsidian, RoundedCornerShape(8.dp))
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            sessionEntries.take(15).forEachIndexed { index, entry ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                  Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = BasaltSurface,
                    border = BorderStroke(1.dp, OutlineBorder)
                  ) {
                    Text(
                      text = "C${entry.tick}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = EmpiricalCyan,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = entry.label,
                      fontFamily = SpaceGroteskFontFamily,
                      fontSize = 12.sp,
                      color = AlabasterWhite,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "${String.format(Locale.US, "%.1f", entry.ratePercent)}% rate · ${String.format(Locale.US, "%.1f", entry.treasuryAfter)}M bal",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = DimSlate
                    )
                  }
                }

                val deltaText = when {
                  entry.treasuryDelta > 0.05 -> "+${String.format(Locale.US, "%.1f", entry.treasuryDelta)}M"
                  entry.treasuryDelta < -0.05 -> "${String.format(Locale.US, "%.1f", entry.treasuryDelta)}M"
                  else -> "—"
                }
                val deltaColor = when {
                  entry.treasuryDelta > 0.05 -> SurplusGreen
                  entry.treasuryDelta < -0.05 -> DeficitRed
                  else -> MutedSlate
                }
                Text(
                  text = deltaText,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  color = deltaColor
                )
              }
              if (index < sessionEntries.take(15).lastIndex) {
                HorizontalDivider(color = OutlineBorder.copy(alpha = 0.5f), thickness = 1.dp)
              }
            }
          }
        }
      } else {
        if (!isSignedIn) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(SmokedObsidian, RoundedCornerShape(8.dp))
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "Sign in to sync and review saved Crucible runs.",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              color = MutedSlate
            )
            OutlinedButton(
              onClick = onRequestSignIn,
              border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.height(48.dp).testTag("ledger_sign_in_button")
            ) {
              Text("Sign In", color = AmberGold, fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp)
            }
          }
        } else if (pastRuns.isEmpty()) {
          Text(
            text = "No archived runs yet. Completed simulations save here automatically.",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate,
            modifier = Modifier
              .fillMaxWidth()
              .background(SmokedObsidian, RoundedCornerShape(8.dp))
              .padding(12.dp)
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pastRuns.take(12).forEach { run ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = SmokedObsidian,
                border = BorderStroke(1.dp, OutlineBorder),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    val timestampLabel = run.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Archived"
                    Text(
                      text = "${run.ticksSurvived}/100 cycles · $timestampLabel",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = EmpiricalCyan
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      IconButton(
                        onClick = {
                          shareLedgerText(
                            context = context,
                            subject = "Crucible Ledger Run (${run.ticksSurvived}/100)",
                            body = "Rate: ${String.format(Locale.US, "%.1f", run.taxRatePercent)}%\nTreasury: ${String.format(Locale.US, "%.1f", run.finalTreasury)}M\nTrust: ${run.civicTrust.toInt()}% · Infra: ${run.infrastructureHealth.toInt()}%\nCycles: ${run.ticksSurvived}/100\n\n${run.outcome}"
                          )
                        },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.Share,
                          contentDescription = "Share saved run",
                          tint = EmpiricalCyan,
                          modifier = Modifier.size(16.dp)
                        )
                      }
                      IconButton(
                        onClick = { onBroadcastRun(run) },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.Campaign,
                          contentDescription = "Post saved run to Forum",
                          tint = AmberGold,
                          modifier = Modifier.size(16.dp)
                        )
                      }
                    }
                  }
                  Text(
                    text = run.outcome.ifBlank { "Simulation run completed" },
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 12.sp,
                    color = AlabasterWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                  ) {
                    Text(
                      text = "Rate ${String.format(Locale.US, "%.1f", run.taxRatePercent)}%",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = AmberGold
                    )
                    Text(
                      text = "${String.format(Locale.US, "%.1f", run.finalTreasury)}M",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = if (run.finalTreasury > 250) SurplusGreen else DeficitRed
                    )
                    Text(
                      text = "Trust ${run.civicTrust.toInt()}%",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = MutedSlate
                    )
                    Text(
                      text = "Infra ${run.infrastructureHealth.toInt()}%",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = MutedSlate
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
}
