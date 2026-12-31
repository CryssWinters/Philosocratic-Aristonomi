package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ConventionDispatch
import com.example.data.model.Warrant
import com.example.data.repository.CodexRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "DiscussionViewModel"

class DiscussionViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = CodexRepository(application)

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  @OptIn(ExperimentalCoroutinesApi::class)
  val dispatches: StateFlow<List<ConventionDispatch>> = repository.observeAuthUid()
    .flatMapLatest { uid ->
      if (uid.isNullOrBlank()) {
        flowOf(emptyList())
      } else {
        repository.observeDispatches().catch { e ->
          Log.e(TAG, "Error observing dispatches", e)
          _statusMessage.value = "Unable to sync convention dispatches: ${e.localizedMessage ?: "Permission denied"}"
          emit(emptyList())
        }
      }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  @OptIn(ExperimentalCoroutinesApi::class)
  val availableWarrants: StateFlow<List<Warrant>> = repository.observeAuthUid()
    .flatMapLatest { uid ->
      if (uid.isNullOrBlank()) flowOf(emptyList())
      else repository.observeWarrants().catch { emit(emptyList()) }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  private val _selectedSector = MutableStateFlow("All")
  val selectedSector: StateFlow<String> = _selectedSector.asStateFlow()

  private val _isPosting = MutableStateFlow(false)
  val isPosting: StateFlow<Boolean> = _isPosting.asStateFlow()

  fun currentUserUid(): String? = Firebase.auth.currentUser?.uid

  fun selectSector(sector: String) {
    _selectedSector.value = sector
  }

  fun postDispatch(
    sector: String,
    title: String,
    body: String,
    warrantRef: String? = null,
    parentDispatchId: String? = null,
    onSuccess: () -> Unit = {}
  ) {
    if (!repository.isSignedIn()) {
      _statusMessage.value = "Sign in with Google to transmit dispatches."
      return
    }
    if (title.isBlank() || body.isBlank()) {
      _statusMessage.value = "Both a subject and dispatch message are required."
      return
    }

    viewModelScope.launch {
      _isPosting.value = true
      try {
        withContext(Dispatchers.IO) {
          repository.postDispatch(
            sector = sector,
            title = title,
            body = body,
            warrantRef = warrantRef,
            parentDispatchId = parentDispatchId
          )
        }
        _statusMessage.value = if (parentDispatchId == null) {
          "Dispatch transmitted to $sector chamber."
        } else {
          "Delegate reply added to thread."
        }
        onSuccess()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to post dispatch", e)
        _statusMessage.value = "Transmission failed: ${e.localizedMessage ?: "Unknown error"}"
      } finally {
        _isPosting.value = false
      }
    }
  }

  fun broadcastSimulationOutcome(
    taxRatePercent: Double,
    treasuryMillions: Double,
    avgTrust: Double,
    avgInfra: Double,
    outcomeMessage: String,
    onSuccess: () -> Unit = {}
  ) {
    if (!repository.isSignedIn()) return
    val summaryBody = buildString {
      append("10% Fiscal Crucible Telemetry Report\n")
      append("- Tax Rate Setting: ${String.format("%.1f", taxRatePercent)}%\n")
      append("- Sovereign Treasury: ${String.format("%.1f", treasuryMillions)} M\n")
      append("- Mean Civic Trust: ${avgTrust.toInt()}%\n")
      append("- Mean Infrastructure: ${avgInfra.toInt()}%\n\n")
      append("Empirical Verdict: $outcomeMessage")
    }
    postDispatch(
      sector = "10% Fiscal Pact",
      title = "Crucible Telemetry (${String.format("%.1f", taxRatePercent)}% Rate)",
      body = summaryBody,
      onSuccess = onSuccess
    )
  }

  fun deleteDispatch(dispatchId: String) {
    if (!repository.isSignedIn()) return
    viewModelScope.launch {
      try {
        withContext(Dispatchers.IO) {
          repository.deleteDispatch(dispatchId)
        }
        _statusMessage.value = "Dispatch removed."
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to delete dispatch", e)
        _statusMessage.value = "Could not delete dispatch: ${e.localizedMessage}"
      }
    }
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }
}
