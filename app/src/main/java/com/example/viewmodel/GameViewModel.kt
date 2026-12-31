package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.GameRun
import com.example.data.repository.CodexRepository
import com.example.game.GameAudioSynth
import com.example.game.SimulationEngine
import com.example.game.SimulationState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CrucibleLedgerEntry(
  val id: Long,
  val tick: Long,
  val label: String,
  val treasuryDelta: Double,
  val treasuryAfter: Double,
  val ratePercent: Double
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = CodexRepository(application)

  private val _simState = MutableStateFlow(SimulationState())
  val simState: StateFlow<SimulationState> = _simState.asStateFlow()

  private val _sessionLedger = MutableStateFlow<List<CrucibleLedgerEntry>>(emptyList())
  val sessionLedger: StateFlow<List<CrucibleLedgerEntry>> = _sessionLedger.asStateFlow()

  @OptIn(ExperimentalCoroutinesApi::class)
  val pastGameRuns: StateFlow<List<GameRun>> = repository.observeAuthUid()
    .flatMapLatest { uid ->
      if (uid.isNullOrBlank()) flowOf(emptyList())
      else repository.observeGameRuns()
        .map { runs -> runs.sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE } }
        .catch { emit(emptyList()) }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  private var tickerJob: Job? = null
  private var nextEntryId = 1L
  private var lastMilestoneTreasury = 1000.0
  private var lastCommittedRate = 10.0

  fun startGame() {
    val initial = SimulationState(isRunning = true)
    _simState.value = initial
    lastMilestoneTreasury = initial.treasuryReservesMillions
    lastCommittedRate = initial.taxRatePercent
    _sessionLedger.value = listOf(
      CrucibleLedgerEntry(
        id = nextEntryId++,
        tick = 0L,
        label = "Charter initialized",
        treasuryDelta = 0.0,
        treasuryAfter = initial.treasuryReservesMillions,
        ratePercent = initial.taxRatePercent
      )
    )
    startTicker()
    GameAudioSynth.playTone(440.0f, 150)
  }

  fun pauseGame() {
    _simState.value = _simState.value.copy(isPaused = true)
  }

  fun resumeGame() {
    _simState.value = _simState.value.copy(isPaused = false)
  }

  fun setTaxRate(newRate: Double) {
    _simState.value = _simState.value.copy(taxRatePercent = newRate.coerceIn(0.0, 10.0))
    GameAudioSynth.playTaxChime()
  }

  fun commitTaxRateChange() {
    val current = _simState.value
    if (!current.isRunning || kotlin.math.abs(current.taxRatePercent - lastCommittedRate) < 0.25) return
    lastCommittedRate = current.taxRatePercent
    appendLedgerEntry(
      tick = current.currentTick,
      label = "Rate set to ${String.format("%.1f", current.taxRatePercent)}%",
      treasuryDelta = 0.0,
      treasuryAfter = current.treasuryReservesMillions,
      ratePercent = current.taxRatePercent
    )
  }

  fun investInfrastructure() {
    val prev = _simState.value
    val next = SimulationEngine.investInfrastructure(prev)
    if (next != prev) {
      _simState.value = next
      appendLedgerEntry(
        tick = next.currentTick,
        label = "Infrastructure fund",
        treasuryDelta = next.treasuryReservesMillions - prev.treasuryReservesMillions,
        treasuryAfter = next.treasuryReservesMillions,
        ratePercent = next.taxRatePercent
      )
      GameAudioSynth.playDividendChime()
    }
  }

  fun grantCivicRelief() {
    val prev = _simState.value
    val next = SimulationEngine.grantCivicRelief(prev)
    if (next != prev) {
      _simState.value = next
      appendLedgerEntry(
        tick = next.currentTick,
        label = "Civic relief dividend",
        treasuryDelta = next.treasuryReservesMillions - prev.treasuryReservesMillions,
        treasuryAfter = next.treasuryReservesMillions,
        ratePercent = next.taxRatePercent
      )
      GameAudioSynth.playDividendChime()
    }
  }

  private fun appendLedgerEntry(
    tick: Long,
    label: String,
    treasuryDelta: Double,
    treasuryAfter: Double,
    ratePercent: Double
  ) {
    val entry = CrucibleLedgerEntry(
      id = nextEntryId++,
      tick = tick,
      label = label,
      treasuryDelta = treasuryDelta,
      treasuryAfter = treasuryAfter,
      ratePercent = ratePercent
    )
    _sessionLedger.value = (listOf(entry) + _sessionLedger.value).take(40)
  }

  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob = viewModelScope.launch {
      while (isActive) {
        delay(1200L) // Each simulation tick represents 1 period
        val current = _simState.value
        if (current.isRunning && !current.isPaused && !current.gameOver) {
          val next = SimulationEngine.step(current)
          _simState.value = next

          if (next.gameOver) {
            appendLedgerEntry(
              tick = next.currentTick,
              label = "Run concluded",
              treasuryDelta = next.treasuryReservesMillions - lastMilestoneTreasury,
              treasuryAfter = next.treasuryReservesMillions,
              ratePercent = next.taxRatePercent
            )
            lastMilestoneTreasury = next.treasuryReservesMillions
            recordRun(next)
            GameAudioSynth.playCrisisWarning()
          } else if (next.currentTick % 10L == 0L) {
            appendLedgerEntry(
              tick = next.currentTick,
              label = "Cycle ${next.currentTick} checkpoint",
              treasuryDelta = next.treasuryReservesMillions - lastMilestoneTreasury,
              treasuryAfter = next.treasuryReservesMillions,
              ratePercent = next.taxRatePercent
            )
            lastMilestoneTreasury = next.treasuryReservesMillions
          }
        }
      }
    }
  }

  private fun recordRun(finalState: SimulationState) {
    if (!repository.isSignedIn()) return
    viewModelScope.launch {
      try {
        val avgTrust = finalState.territories.map { it.citizenTrust }.average()
        val avgInfra = finalState.territories.map { it.infrastructureRating }.average()
        repository.recordGameRun(
          GameRun(
            taxRatePercent = finalState.taxRatePercent,
            finalTreasury = finalState.treasuryReservesMillions,
            civicTrust = avgTrust,
            infrastructureHealth = avgInfra,
            outcome = finalState.outcomeMessage,
            ticksSurvived = finalState.currentTick
          )
        )
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    tickerJob?.cancel()
  }
}
