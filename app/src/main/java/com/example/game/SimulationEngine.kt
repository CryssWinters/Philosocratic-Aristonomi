package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class Territory(
  val name: String,
  val populationMillions: Double,
  val baseGdpBillions: Double,
  var economicVelocity: Double = 1.0,
  var infrastructureRating: Double = 80.0,
  var citizenTrust: Double = 80.0
)

data class SimulationState(
  val taxRatePercent: Double = 10.0,
  val treasuryReservesMillions: Double = 1000.0,
  val totalTaxRevenueCollectedMillions: Double = 0.0,
  val currentTick: Long = 0L,
  val isRunning: Boolean = false,
  val isPaused: Boolean = false,
  val gameOver: Boolean = false,
  val outcomeMessage: String = "",
  val territories: List<Territory> = listOf(
    Territory("Aetheria (Tech & Innovation)", 12.5, 450.0),
    Territory("Solaria (Agriculture & Solar)", 18.0, 310.0),
    Territory("Veritas (Civic Services & Research)", 8.2, 280.0),
    Territory("Borealis (Industry & Minerals)", 14.1, 390.0)
  ),
  val recentEvent: String = "Charter opened. Suggested tax raise capped at 10% (never above)."
)

object SimulationEngine {

  fun step(current: SimulationState): SimulationState {
    if (current.gameOver || current.isPaused || !current.isRunning) return current

    val nextTick = current.currentTick + 1
    val rate = current.taxRatePercent / 100.0

    // Economic model for a suggested tax raise capped at 10% (never above):
    // 10% is the hard ceiling—rates near 8–10% sustain public yield;
    // rates below 6% risk underfunding infrastructure over time.
    var totalYield = 0.0
    val updatedTerritories = current.territories.map { t ->
      // Velocity drift
      val taxFriction = when {
        current.taxRatePercent > 10.0 -> (current.taxRatePercent - 10.0) * 0.02
        current.taxRatePercent < 6.0 -> -0.005 // slight boost to short term private velocity
        else -> 0.002 // steady state equilibrium within the 10% cap
      }

      val newVelocity = (t.economicVelocity - taxFriction + Random.nextDouble(-0.01, 0.015))
        .coerceIn(0.4, 1.8)

      // Territory output
      val output = (t.baseGdpBillions * newVelocity) / 365.0
      val territoryTax = output * rate * 1000.0 // in millions
      totalYield += territoryTax

      // Infrastructure maintenance from treasury
      val infraMaintenance = if (current.treasuryReservesMillions > 200.0) 0.3 else -0.8
      val newInfra = (t.infrastructureRating + infraMaintenance + Random.nextDouble(-0.2, 0.2))
        .coerceIn(0.0, 100.0)

      // Citizen trust depends on infra, stability, and tax reasonableness
      val trustDelta = when {
        current.taxRatePercent in 6.0..10.0 && newInfra > 70.0 -> 0.4
        current.taxRatePercent > 10.0 -> -0.9
        newInfra < 40.0 -> -1.2
        else -> -0.1
      }
      val newTrust = (t.citizenTrust + trustDelta + Random.nextDouble(-0.3, 0.3))
        .coerceIn(0.0, 100.0)

      t.copy(
        economicVelocity = newVelocity,
        infrastructureRating = newInfra,
        citizenTrust = newTrust
      )
    }

    // Public investments drain treasury, tax yield replenishes
    val publicDividendCost = 45.0 // cost per tick to run consortium programs
    val newTreasury = max(0.0, current.treasuryReservesMillions + totalYield - publicDividendCost)
    val avgTrust = updatedTerritories.map { it.citizenTrust }.average()
    val avgInfra = updatedTerritories.map { it.infrastructureRating }.average()

    // Random encounters
    var eventText = current.recentEvent
    if (nextTick % 10 == 0L) {
      eventText = when (Random.nextInt(5)) {
        0 -> "Public transport network modernized from 10% tax dividend."
        1 -> "Citizens praise transparent allocation of infrastructure reserves."
        2 -> "Market volatility absorbed cleanly by sovereign treasury buffers."
        3 -> "Research initiative in Veritas reveals 10% tax rate maximizes long-term civic cohesion."
        else -> "Civic solidarity reaches historic benchmark across all sectors."
      }
    }

    // Victory or Game Over conditions
    var isOver = false
    var verdict = ""
    if (avgTrust <= 15.0) {
      isOver = true
      verdict = "Consortium Dissolved: Extreme civic unrest from perceived systemic extraction."
    } else if (newTreasury <= 0.0 && avgInfra < 30.0) {
      isOver = true
      verdict = "Consortium Insolvent: Sovereign debt default collapsed basic infrastructure."
    } else if (nextTick >= 100L) {
      isOver = true
      verdict = "Consortium Flourishing: 10% fiscal pivot successfully harmonized empirical growth and civic dignity!"
    }

    return current.copy(
      currentTick = nextTick,
      treasuryReservesMillions = newTreasury,
      totalTaxRevenueCollectedMillions = current.totalTaxRevenueCollectedMillions + totalYield,
      territories = updatedTerritories,
      recentEvent = eventText,
      gameOver = isOver,
      outcomeMessage = verdict
    )
  }

  fun investInfrastructure(state: SimulationState): SimulationState {
    if (state.treasuryReservesMillions < 150.0) return state
    val updated = state.territories.map {
      it.copy(
        infrastructureRating = min(100.0, it.infrastructureRating + 8.0),
        citizenTrust = min(100.0, it.citizenTrust + 4.0)
      )
    }
    return state.copy(
      treasuryReservesMillions = state.treasuryReservesMillions - 150.0,
      territories = updated,
      recentEvent = "Emergency Infrastructure Dividend deployed: +8% infrastructure across all sectors."
    )
  }

  fun grantCivicRelief(state: SimulationState): SimulationState {
    if (state.treasuryReservesMillions < 100.0) return state
    val updated = state.territories.map {
      it.copy(
        citizenTrust = min(100.0, it.citizenTrust + 10.0),
        economicVelocity = min(1.8, it.economicVelocity + 0.1)
      )
    }
    return state.copy(
      treasuryReservesMillions = state.treasuryReservesMillions - 100.0,
      territories = updated,
      recentEvent = "Direct Civic Dividend distributed: Citizen trust surged +10%."
    )
  }
}
