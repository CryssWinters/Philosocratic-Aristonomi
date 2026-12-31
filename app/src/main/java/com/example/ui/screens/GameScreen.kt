package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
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
import com.example.viewmodel.GameViewModel

@Composable
fun GameScreen(
  viewModel: GameViewModel,
  onBroadcastOutcomeToChambers: (
    taxRatePercent: Double,
    treasuryMillions: Double,
    avgTrust: Double,
    avgInfra: Double,
    outcomeMessage: String
  ) -> Unit = { _, _, _, _, _ -> }
) {
  val simState by viewModel.simState.collectAsState()
  val scrollState = rememberScrollState()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("game_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
        .verticalScroll(scrollState)
    ) {
      // Header: Game Title Lockup & Status
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "THE 10% FISCAL CRUCIBLE",
            fontFamily = CinzelFontFamily,
            fontSize = 18.sp,
            color = AmberGold
          )
          Text(
            text = "Orbital Colony Policy Simulation",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = BasaltSurface,
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
        ) {
          Text(
            text = "CYCLE ${simState.currentTick}/100",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = if (simState.isRunning && !simState.isPaused) SurplusGreen else MutedSlate,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }

      // Start CTA Overlay if not running
      if (!simState.isRunning && !simState.gameOver) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = BasaltSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "ORBITAL FISCAL CHARTER",
              fontFamily = CinzelFontFamily,
              fontSize = 16.sp,
              color = AmberGold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Test a suggested tax raise up to 10%—never above—across four orbital sectors. Balance public infrastructure dividends with civic trust, and broadcast results to the Forum.",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
              lineHeight = 18.sp,
              color = AlabasterWhite
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
              onClick = { viewModel.startGame() },
              colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("start_simulation_button")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Initialize 10% Simulation", fontFamily = SpaceGroteskFontFamily, fontSize = 14.sp)
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }

      // Active Playfield & Telemetry Clusters
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text("COMMONS TREASURY", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedSlate)
              Text(
                text = "${String.format("%.1f", simState.treasuryReservesMillions)} M",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 18.sp,
                color = if (simState.treasuryReservesMillions > 250) SurplusGreen else DeficitRed
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("TOTAL PACT YIELD", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedSlate)
              Text(
                text = "+${String.format("%.1f", simState.totalTaxRevenueCollectedMillions)} M",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 16.sp,
                color = EmpiricalCyan
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "SUGGESTED TAX RAISE (MAX 10%): ${String.format("%.1f", simState.taxRatePercent)}%",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = AmberGold
          )
          Slider(
            value = simState.taxRatePercent.coerceIn(0.0, 10.0).toFloat(),
            onValueChange = { viewModel.setTaxRate(it.toDouble()) },
            onValueChangeFinished = { viewModel.commitTaxRateChange() },
            valueRange = 0f..10f,
            steps = 19,
            colors = SliderDefaults.colors(
              thumbColor = AmberGold,
              activeTrackColor = AmberGold,
              inactiveTrackColor = DimSlate
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("tax_rate_slider")
          )

          Text(
            text = "EVENT LOG: ${simState.recentEvent}",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = AlabasterWhite,
            modifier = Modifier
              .background(SmokedObsidian, RoundedCornerShape(6.dp))
              .padding(8.dp)
              .fillMaxWidth()
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "CONSORTIUM SECTORS (EMPIRICAL HEALTH)",
        fontFamily = CinzelFontFamily,
        fontSize = 14.sp,
        color = AmberGold,
        modifier = Modifier.padding(vertical = 4.dp)
      )

      simState.territories.forEach { territory ->
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = territory.name,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 13.sp,
                color = AlabasterWhite
              )
              Text(
                text = "Velocity: ${String.format("%.2f", territory.economicVelocity)}x",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = EmpiricalCyan
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("Infra", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedSlate, modifier = Modifier.width(36.dp))
              LinearProgressIndicator(
                progress = { (territory.infrastructureRating / 100.0).toFloat() },
                color = AmberGold,
                trackColor = BasaltSurface,
                modifier = Modifier
                  .weight(1f)
                  .height(6.dp)
              )
              Text(
                " ${territory.infrastructureRating.toInt()}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = AlabasterWhite
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("Trust", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedSlate, modifier = Modifier.width(36.dp))
              LinearProgressIndicator(
                progress = { (territory.citizenTrust / 100.0).toFloat() },
                color = if (territory.citizenTrust > 50) EmpiricalCyan else DeficitRed,
                trackColor = BasaltSurface,
                modifier = Modifier
                  .weight(1f)
                  .height(6.dp)
              )
              Text(
                " ${territory.citizenTrust.toInt()}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = AlabasterWhite
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = { viewModel.investInfrastructure() },
          enabled = simState.isRunning && !simState.isPaused && simState.treasuryReservesMillions >= 150,
          colors = ButtonDefaults.buttonColors(containerColor = BasaltSurface, contentColor = AmberGold),
          border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("invest_infrastructure_button")
        ) {
          Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Infra Fund (-150M)", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp)
        }

        Button(
          onClick = { viewModel.grantCivicRelief() },
          enabled = simState.isRunning && !simState.isPaused && simState.treasuryReservesMillions >= 100,
          colors = ButtonDefaults.buttonColors(containerColor = BasaltSurface, contentColor = EmpiricalCyan),
          border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.6f)),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("grant_civic_relief_button")
        ) {
          Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Relief Div (-100M)", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
      ) {
        if (simState.isRunning && !simState.gameOver) {
          OutlinedButton(
            onClick = {
              if (simState.isPaused) viewModel.resumeGame() else viewModel.pauseGame()
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(48.dp).testTag("pause_toggle_button")
          ) {
            Icon(
              imageVector = if (simState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
              contentDescription = null
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (simState.isPaused) "Resume" else "Pause", fontFamily = SpaceGroteskFontFamily)
          }
        }
      }

      if (simState.gameOver) {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = BasaltSurface),
          border = androidx.compose.foundation.BorderStroke(1.5.dp, AmberGold),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "SIMULATION OUTCOME",
              fontFamily = CinzelFontFamily,
              fontSize = 16.sp,
              color = AmberGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = simState.outcomeMessage,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
              color = AlabasterWhite,
              lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = {
                  val avgTrust = simState.territories.map { it.citizenTrust }.average()
                  val avgInfra = simState.territories.map { it.infrastructureRating }.average()
                  onBroadcastOutcomeToChambers(
                    simState.taxRatePercent,
                    simState.treasuryReservesMillions,
                    avgTrust,
                    avgInfra,
                    simState.outcomeMessage
                  )
                },
                colors = ButtonDefaults.buttonColors(containerColor = SmokedObsidian, contentColor = EmpiricalCyan),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("broadcast_outcome_button")
              ) {
                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Broadcast", fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp)
              }

              Button(
                onClick = { viewModel.startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("resimulate_button")
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Re-simulate", fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp)
              }
            }
          }
        }
      }
    }
  }
}
