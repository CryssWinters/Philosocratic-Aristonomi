package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GrokClient
import com.example.data.elforum.BranchDef
import com.example.data.elforum.ConduitProvider
import com.example.data.elforum.ConduitTurn
import com.example.data.elforum.ElForumAudio
import com.example.data.elforum.ElForumDefaults
import com.example.data.elforum.ElForumRepository
import com.example.data.elforum.ElForumRoute
import com.example.data.elforum.FolioEntry
import com.example.data.elforum.FolioGenre
import com.example.data.elforum.FolioReply
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "ElForumViewModel"

class ElForumViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = ElForumRepository(application)

  private val _darkPaperMode = MutableStateFlow(repository.loadDarkPaperMode())
  val darkPaperMode: StateFlow<Boolean> = _darkPaperMode.asStateFlow()

  private val _soundMuted = MutableStateFlow(repository.loadSoundMuted())
  val soundMuted: StateFlow<Boolean> = _soundMuted.asStateFlow()

  private val _customBranches = MutableStateFlow(repository.loadCustomBranches())
  val allBranches: StateFlow<List<BranchDef>> = combine(_customBranches) { (custom) ->
    ElForumDefaults.coreBranches + custom
  }.stateIn(viewModelScope, SharingStarted.Eagerly, ElForumDefaults.coreBranches + _customBranches.value)

  private val _folios = MutableStateFlow(repository.loadFolios())
  val folios: StateFlow<List<FolioEntry>> = _folios.asStateFlow()

  // Browser URL history stack
  private val initialPath = normalizePath(repository.loadLastPath())
  private val _history = MutableStateFlow(listOf(initialPath))
  private val _historyIndex = MutableStateFlow(0)

  val currentPath: StateFlow<String> = combine(_history, _historyIndex) { stack, idx ->
    stack.getOrElse(idx.coerceIn(0, (stack.size - 1).coerceAtLeast(0))) { ElForumDefaults.DEFAULT_PATH }
  }.stateIn(viewModelScope, SharingStarted.Eagerly, initialPath)

  val canGoBack: StateFlow<Boolean> = combine(_historyIndex) { (idx) -> idx > 0 }
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  val canGoForward: StateFlow<Boolean> = combine(_history, _historyIndex) { stack, idx -> idx < stack.lastIndex }
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  val currentRoute: StateFlow<ElForumRoute> = combine(currentPath, allBranches) { path, branches ->
    resolveRoute(path, branches)
  }.stateIn(viewModelScope, SharingStarted.Eagerly, resolveRoute(initialPath, ElForumDefaults.coreBranches + _customBranches.value))

  // Ledger filters
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedGenre = MutableStateFlow<FolioGenre?>(null)
  val selectedGenre: StateFlow<FolioGenre?> = _selectedGenre.asStateFlow()

  private val _selectedLetter = MutableStateFlow<Char?>(null)
  val selectedLetter: StateFlow<Char?> = _selectedLetter.asStateFlow()

  private val _selectedBranchFilter = MutableStateFlow<String?>(null)
  val selectedBranchFilter: StateFlow<String?> = _selectedBranchFilter.asStateFlow()

  // Active Conduit state
  private val _systemInstructions = MutableStateFlow(repository.loadSystemInstructions())
  val systemInstructions: StateFlow<String> = _systemInstructions.asStateFlow()

  private val _conduitProvider = MutableStateFlow(ConduitProvider.GEMINI)
  val conduitProvider: StateFlow<ConduitProvider> = _conduitProvider.asStateFlow()

  private val _conduitBranchSlug = MutableStateFlow("philosophy")
  val conduitBranchSlug: StateFlow<String> = _conduitBranchSlug.asStateFlow()

  private val _conduitTurns = MutableStateFlow<List<ConduitTurn>>(emptyList())
  val conduitTurns: StateFlow<List<ConduitTurn>> = _conduitTurns.asStateFlow()

  private val _conduitLoading = MutableStateFlow(false)
  val conduitLoading: StateFlow<Boolean> = _conduitLoading.asStateFlow()

  private val _conduitError = MutableStateFlow<String?>(null)
  val conduitError: StateFlow<String?> = _conduitError.asStateFlow()

  private val _statusNotice = MutableStateFlow<String?>(null)
  val statusNotice: StateFlow<String?> = _statusNotice.asStateFlow()

  private val _reloadNonce = MutableStateFlow(0)
  val reloadNonce: StateFlow<Int> = _reloadNonce.asStateFlow()

  val grokConfigured: Boolean
    get() = GrokClient.isConfigured()

  fun toggleDarkPaperMode() {
    val next = !_darkPaperMode.value
    _darkPaperMode.value = next
    repository.saveDarkPaperMode(next)
  }

  fun toggleSoundMuted() {
    val next = !_soundMuted.value
    _soundMuted.value = next
    repository.saveSoundMuted(next)
    if (!next) {
      ElForumAudio.playRelayClick(isMuted = false)
    }
  }

  fun navigate(rawInput: String) {
    val normalized = normalizePath(rawInput)
    val stack = _history.value
    val idx = _historyIndex.value
    val current = stack.getOrElse(idx) { ElForumDefaults.DEFAULT_PATH }
    if (normalized == current) {
      playNavSound(normalized)
      _reloadNonce.value += 1
      return
    }
    val trimmed = stack.take((idx + 1).coerceAtMost(stack.size))
    _history.value = trimmed + normalized
    _historyIndex.value = trimmed.size
    repository.saveLastPath(normalized)
    playNavSound(normalized)
  }

  fun goBack() {
    val idx = _historyIndex.value
    if (idx <= 0) return
    val nextIdx = idx - 1
    _historyIndex.value = nextIdx
    val path = _history.value[nextIdx]
    repository.saveLastPath(path)
    playNavSound(path)
  }

  fun goForward() {
    val idx = _historyIndex.value
    val stack = _history.value
    if (idx >= stack.lastIndex) return
    val nextIdx = idx + 1
    _historyIndex.value = nextIdx
    val path = stack[nextIdx]
    repository.saveLastPath(path)
    playNavSound(path)
  }

  fun reload() {
    _reloadNonce.value += 1
    playNavSound(currentPath.value)
  }

  private fun playNavSound(path: String) {
    val slug = extractSlug(path)
    if (slug == "music" || slug == "musictheory") {
      ElForumAudio.playPureFifthChime(_soundMuted.value)
    } else {
      ElForumAudio.playRelayClick(_soundMuted.value)
    }
  }

  fun findBranchBySlug(slug: String): BranchDef? {
    val clean = slug.lowercase(Locale.ROOT).trim().removePrefix("/")
    return allBranches.value.firstOrNull { b ->
      b.slug == clean || b.aliases.any { it.equals(clean, ignoreCase = true) }
    }
  }

  fun defineCustomBranch(
    slug: String,
    title: String,
    shortLabel: String,
    definition: String,
    scope: String,
    epigraph: String,
    inquiriesRaw: String,
    termsRaw: String
  ): Boolean {
    val cleanSlug = sanitizeSlug(slug)
    if (cleanSlug.isBlank() || title.isBlank() || definition.isBlank()) {
      _statusNotice.value = "Provide a title and formal definition to register /$cleanSlug."
      return false
    }
    val inquiries = inquiriesRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
    val terms = termsRaw.split(",", ";", "\n").map { it.trim() }.filter { it.isNotBlank() }
    val newBranch = BranchDef(
      slug = cleanSlug,
      title = title.trim(),
      shortLabel = shortLabel.trim().ifBlank { "Custom Branch" },
      definition = definition.trim(),
      scope = scope.trim().ifBlank { "User-defined branch of inquiry." },
      epigraph = epigraph.trim(),
      guidingInquiries = inquiries,
      workingTerms = terms,
      relatedSlugs = listOf("philosophy", "systems").filter { it != cleanSlug },
      isCustom = true
    )
    val updated = _customBranches.value.filterNot { it.slug == cleanSlug } + newBranch
    _customBranches.value = updated
    repository.saveCustomBranches(updated)
    repository.saveLastPath("el.forum/$cleanSlug")
    ElForumAudio.playRelayClick(_soundMuted.value)
    _statusNotice.value = "Defined /$cleanSlug locally."
    navigate("el.forum/$cleanSlug")
    return true
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun toggleGenreFilter(genre: FolioGenre?) {
    _selectedGenre.value = if (_selectedGenre.value == genre) null else genre
  }

  fun toggleLetterFilter(letter: Char?) {
    _selectedLetter.value = if (_selectedLetter.value == letter) null else letter
  }

  fun setBranchFilter(slug: String?) {
    _selectedBranchFilter.value = if (_selectedBranchFilter.value == slug) null else slug
  }

  fun clearLedgerFilters() {
    _searchQuery.value = ""
    _selectedGenre.value = null
    _selectedLetter.value = null
    _selectedBranchFilter.value = null
  }

  fun inscribeFolio(
    title: String,
    genre: FolioGenre,
    branchSlug: String,
    body: String,
    marginalia: String,
    author: String
  ): FolioEntry? {
    val cleanTitle = title.trim()
    val cleanBody = body.trim()
    if (cleanTitle.isBlank() || cleanBody.isBlank()) {
      _statusNotice.value = "Title and folio prose are required."
      return null
    }
    val nextNum = repository.loadNextAccessionNumber(_folios.value.size)
    repository.saveNextAccessionNumber(nextNum + 1)
    val accession = String.format(Locale.US, "AW-%04d", nextNum)
    val resolvedBranch = findBranchBySlug(branchSlug)?.slug ?: "philosophy"

    val entry = FolioEntry(
      id = "folio_${System.currentTimeMillis()}_$nextNum",
      accessionNo = accession,
      title = cleanTitle,
      genre = genre,
      branchSlug = resolvedBranch,
      body = cleanBody,
      marginalia = marginalia.trim(),
      author = author.trim().ifBlank { "Reader" },
      createdAtMs = System.currentTimeMillis()
    )
    val updated = listOf(entry) + _folios.value
    _folios.value = updated
    repository.saveFolios(updated)
    ElForumAudio.playRelayClick(_soundMuted.value)
    _statusNotice.value = "Inscribed $accession into /$resolvedBranch."
    return entry
  }

  fun addReply(folioId: String, author: String, text: String) {
    val cleanText = text.trim()
    if (cleanText.isBlank()) return
    val reply = FolioReply(
      id = "rep_${System.currentTimeMillis()}",
      author = author.trim().ifBlank { "Reader" },
      text = cleanText,
      timestampMs = System.currentTimeMillis()
    )
    val updated = _folios.value.map { folio ->
      if (folio.id == folioId) folio.copy(replies = folio.replies + reply) else folio
    }
    _folios.value = updated
    repository.saveFolios(updated)
    ElForumAudio.playRelayClick(_soundMuted.value)
  }

  fun updateSystemInstructions(text: String) {
    _systemInstructions.value = text
    repository.saveSystemInstructions(text)
  }

  fun applyBranchPresetToConduit(slug: String) {
    val branch = findBranchBySlug(slug) ?: return
    _conduitBranchSlug.value = branch.slug
    val preset = ElForumDefaults.branchSystemPreset(branch)
    _systemInstructions.value = preset
    repository.saveSystemInstructions(preset)
    navigate("el.forum/conduit")
    _statusNotice.value = "Loaded /${branch.slug} directive into Conduit."
  }

  fun setConduitProvider(provider: ConduitProvider) {
    _conduitProvider.value = provider
    _conduitError.value = null
  }

  fun setConduitBranch(slug: String) {
    val branch = findBranchBySlug(slug) ?: return
    _conduitBranchSlug.value = branch.slug
  }

  fun sendConduitMessage(rawPrompt: String) {
    val prompt = rawPrompt.trim()
    if (prompt.isBlank() || _conduitLoading.value) return

    val activeBranch = findBranchBySlug(_conduitBranchSlug.value)
    val branchSlug = activeBranch?.slug ?: "philosophy"
    val userTurn = ConduitTurn(
      id = "turn_u_${System.currentTimeMillis()}",
      role = "user",
      providerLabel = "Reader",
      branchSlug = branchSlug,
      text = prompt,
      timestampMs = System.currentTimeMillis()
    )
    _conduitTurns.value = _conduitTurns.value + userTurn
    _conduitError.value = null

    val provider = _conduitProvider.value
    if (provider == ConduitProvider.GROK && !GrokClient.isConfigured()) {
      _conduitError.value = GrokClient.missingKeyMessage()
      return
    }

    val directive = _systemInstructions.value.trim().ifBlank { ElForumDefaults.DEFAULT_SYSTEM_INSTRUCTIONS }
    val recentHistory = _conduitTurns.value.dropLast(1).takeLast(6).map {
      it.role to it.text.take(600)
    }

    viewModelScope.launch {
      _conduitLoading.value = true
      try {
        when (provider) {
          ConduitProvider.GROK -> {
            val result = withTimeout(60_000L) {
              GrokClient.sendChat(
                systemPrompt = directive,
                userMessage = prompt,
                recentHistory = recentHistory
              )
            }
            result.onSuccess { text ->
              appendAssistantTurn(text, "Grok", branchSlug)
            }.onFailure { err ->
              _conduitError.value = err.localizedMessage ?: "Grok request failed."
            }
          }

          ConduitProvider.GEMINI -> {
            val model = Firebase.ai.generativeModel(
              modelName = "gemini-3.8-flash",
              systemInstruction = content { text(directive) }
            )
            val contextPrefix = if (recentHistory.isEmpty()) {
              ""
            } else {
              recentHistory.joinToString("\n") { (r, t) ->
                "${if (r == "user") "Reader" else "Conduit"}: $t"
              } + "\n\n"
            }
            val response = withTimeout(60_000L) {
              model.generateContent("${contextPrefix}Reader: $prompt")
            }
            val output = response.text?.trim().orEmpty()
            if (output.isBlank()) {
              _conduitError.value = "Gemini returned an empty response."
            } else {
              appendAssistantTurn(output, "Gemini", branchSlug)
            }
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Conduit request failed", e)
        _conduitError.value = e.localizedMessage ?: "Unable to reach the selected model."
      } finally {
        _conduitLoading.value = false
      }
    }
  }

  private fun appendAssistantTurn(text: String, providerLabel: String, branchSlug: String) {
    val turn = ConduitTurn(
      id = "turn_a_${System.currentTimeMillis()}",
      role = "assistant",
      providerLabel = providerLabel,
      branchSlug = branchSlug,
      text = text,
      timestampMs = System.currentTimeMillis()
    )
    _conduitTurns.value = _conduitTurns.value + turn
  }

  fun transcribeTurnToFolio(turn: ConduitTurn) {
    if (turn.transcribedFolioId != null) return
    val idx = _conduitTurns.value.indexOfFirst { it.id == turn.id }
    val precedingUser = if (idx > 0) _conduitTurns.value[idx - 1].takeIf { it.role == "user" } else null
    val title = precedingUser?.text
      ?.take(56)
      ?.trimEnd('.', ',', ' ', ';')
      ?.ifBlank { "Conduit Note · ${turn.providerLabel}" }
      ?: "Conduit Note · ${turn.providerLabel}"

    val body = buildString {
      if (precedingUser != null) {
        appendLine("Prompt: ${precedingUser.text}")
        appendLine()
      }
      append(turn.text)
    }

    val created = inscribeFolio(
      title = title,
      genre = FolioGenre.EPISTLE,
      branchSlug = turn.branchSlug,
      body = body,
      marginalia = "Transcribed from Conduit (${turn.providerLabel})",
      author = turn.providerLabel
    ) ?: return

    _conduitTurns.value = _conduitTurns.value.map {
      if (it.id == turn.id) it.copy(transcribedFolioId = created.id) else it
    }
  }

  fun buildCompactPromptExport(): String =
    repository.buildCompactPrompt(_systemInstructions.value, allBranches.value, _folios.value)

  fun buildMarkdownExport(): String =
    repository.buildMarkdownDossier(_systemInstructions.value, allBranches.value, _folios.value)

  fun buildJsonExport(): String =
    repository.buildJsonExport(_systemInstructions.value, allBranches.value, _folios.value)

  fun clearStatusNotice() {
    _statusNotice.value = null
  }

  private fun normalizePath(raw: String): String {
    var clean = raw.trim()
      .removePrefix("https://")
      .removePrefix("http://")
      .trimEnd('/')
    if (clean.startsWith("el.forum", ignoreCase = true)) {
      clean = clean.substringAfter("el.forum").trimStart('/')
    } else if (clean.startsWith("/")) {
      clean = clean.trimStart('/')
    }
    val slug = sanitizeSlug(clean.substringBefore("/").substringBefore("?"))
    if (slug.isBlank()) return ElForumDefaults.DEFAULT_PATH
    // Canonical alias handling for /musictheory -> /music
    val canonical = if (slug == "musictheory") "music" else slug
    return "el.forum/$canonical"
  }

  private fun extractSlug(path: String): String =
    path.substringAfter("el.forum/", missingDelimiterValue = "ledger")
      .substringBefore("/")
      .lowercase(Locale.ROOT)
      .trim()

  private fun sanitizeSlug(raw: String): String =
    raw.lowercase(Locale.ROOT)
      .replace(Regex("[^a-z0-9-]"), "")
      .trim('-')

  private fun resolveRoute(path: String, branches: List<BranchDef>): ElForumRoute {
    return when (val slug = extractSlug(path)) {
      "", "ledger" -> ElForumRoute.Ledger
      "branches" -> ElForumRoute.Branches
      "conduit" -> ElForumRoute.Conduit
      else -> {
        val match = branches.firstOrNull { b ->
          b.slug == slug || b.aliases.any { it.equals(slug, ignoreCase = true) }
        }
        if (match != null) {
          ElForumRoute.Branch(match.slug)
        } else {
          ElForumRoute.UndefinedBranch(slug)
        }
      }
    }
  }
}
