package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Warrant
import com.example.data.repository.CodexRepository
import kotlinx.coroutines.CancellationException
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

class CodexViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = CodexRepository(application)

  @OptIn(ExperimentalCoroutinesApi::class)
  val warrants: StateFlow<List<Warrant>> = repository.observeAuthUid()
    .flatMapLatest { uid ->
      if (uid.isNullOrBlank()) flowOf(emptyList())
      else repository.observeWarrants().catch { emit(emptyList()) }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedAffectFilter = MutableStateFlow<String?>(null)
  val selectedAffectFilter: StateFlow<String?> = _selectedAffectFilter.asStateFlow()

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectAffectFilter(affect: String?) {
    _selectedAffectFilter.value = if (_selectedAffectFilter.value == affect) null else affect
  }

  fun toggleActive(warrant: Warrant) {
    if (!repository.isSignedIn()) return
    viewModelScope.launch {
      try {
        repository.toggleWarrantActive(warrant.id, warrant.isActive)
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
      }
    }
  }

  fun deleteWarrant(warrantId: String) {
    if (!repository.isSignedIn()) return
    viewModelScope.launch {
      try {
        repository.deleteWarrant(warrantId)
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
      }
    }
  }

  fun seedDefaultPhilosophicalAxioms() {
    if (!repository.isSignedIn()) return
    viewModelScope.launch {
      try {
        repository.createWarrant(
          title = "The 10% Fiscal Equilibrium",
          affectName = "Solidarity",
          empiricalAnchor = "A suggested tax raise capped at 10%—never above—funds resilient public services while keeping private velocity unthrottled.",
          philosophicalWarrant = "More to warrant the affect: Civic trust is an empirical response to guaranteed common infrastructure.",
          counterIllusion = "Distinguishes earned civic interdependence from bureaucratic extraction.",
          isActive = true
        )
        repository.createWarrant(
          title = "Phenomenological Wonder (The Amaze)",
          affectName = "Amaze",
          empiricalAnchor = "Coordinated human cooperation produces complex societal systems that no single mind could orchestrate.",
          philosophicalWarrant = "Aesthetic reverence for collective coordination is warranted by observable distributed harmony.",
          counterIllusion = "Reverence grounded in real emergent cooperation, not romantic illusion.",
          isActive = true
        )
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
      }
    }
  }
}
