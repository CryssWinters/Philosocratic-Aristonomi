package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GrokClient
import com.example.data.model.Warrant
import com.example.data.repository.CodexRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "PresenceViewModel"

sealed interface PresenceUiState {
  data object Idle : PresenceUiState
  data object Connecting : PresenceUiState
  data class Streaming(val partialResponse: String) : PresenceUiState
  data class Success(val responseText: String) : PresenceUiState
  data class Error(val message: String) : PresenceUiState
}

data class DistilledWarrantDraft(
  val title: String,
  val affectName: String,
  val empiricalAnchor: String,
  val philosophicalWarrant: String,
  val counterIllusion: String
)

data class GroundingSource(
  val title: String,
  val uri: String,
  val domain: String
)

enum class BriefingModelMode(val label: String) {
  GEMINI("Presence"),
  GROK("Grok"),
  BOTH("Both")
}

data class ChatMessage(
  val role: String, // "user" or "presence"
  val text: String,
  val sources: List<GroundingSource> = emptyList(),
  val searchQueries: List<String> = emptyList(),
  val provider: String = "presence", // "user", "presence", or "grok"
  val isFastMode: Boolean = false
)

class PresenceViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = CodexRepository(application)

  @OptIn(ExperimentalCoroutinesApi::class)
  val activeWarrants: StateFlow<List<Warrant>> = repository.observeAuthUid()
    .flatMapLatest { uid ->
      if (uid.isNullOrBlank()) flowOf(emptyList())
      else repository.observeWarrants().catch { emit(emptyList()) }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  private val _uiState = MutableStateFlow<PresenceUiState>(PresenceUiState.Idle)
  val uiState: StateFlow<PresenceUiState> = _uiState.asStateFlow()

  private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
    listOf(
      ChatMessage(
        role = "presence",
        text = "Welcome to the Briefing Hall. Ask about the platform, 10+ policy means, global opinion trade-offs, or share an image for review."
      )
    )
  )
  val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

  private val _draftWarrant = MutableStateFlow<DistilledWarrantDraft?>(null)
  val draftWarrant: StateFlow<DistilledWarrantDraft?> = _draftWarrant.asStateFlow()

  private val _modelMode = MutableStateFlow(BriefingModelMode.GEMINI)
  val modelMode: StateFlow<BriefingModelMode> = _modelMode.asStateFlow()

  private val _searchGroundingEnabled = MutableStateFlow(true)
  val searchGroundingEnabled: StateFlow<Boolean> = _searchGroundingEnabled.asStateFlow()

  val grokConfigured: Boolean
    get() = GrokClient.isConfigured()

  private val _publishStatus = MutableStateFlow<String?>(null)
  val publishStatus: StateFlow<String?> = _publishStatus.asStateFlow()

  private val _latestVoiceReplyEvent = MutableStateFlow<Pair<Long, String>?>(null)
  val latestVoiceReplyEvent: StateFlow<Pair<Long, String>?> = _latestVoiceReplyEvent.asStateFlow()

  fun setModelMode(mode: BriefingModelMode) {
    _modelMode.value = mode
    if (_uiState.value is PresenceUiState.Error) {
      _uiState.value = PresenceUiState.Idle
    }
  }

  fun setSearchGroundingEnabled(enabled: Boolean) {
    _searchGroundingEnabled.value = enabled
  }

  fun toggleSearchGrounding() {
    _searchGroundingEnabled.value = !_searchGroundingEnabled.value
  }

  private val conversationalModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      tools = listOf(Tool.googleSearch()),
      generationConfig = generationConfig {
        thinkingConfig = thinkingConfig {
          thinkingLevel = ThinkingLevel.LOW
        }
      }
    )
  }

  private val fastConversationalModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = generationConfig {
        thinkingConfig = thinkingConfig {
          thinkingLevel = ThinkingLevel.MINIMAL
        }
      }
    )
  }

  private val structuredWarrantModel by lazy {
    val warrantSchema = Schema.obj(
      mapOf(
        "title" to Schema.string("Short philosophical thesis title"),
        "affectName" to Schema.string("Primary felt affect (e.g. Wonder, Solidarity, Scarcity, Dignity)"),
        "empiricalAnchor" to Schema.string("Concrete observed data, metrics, or factual context"),
        "philosophicalWarrant" to Schema.string("Reasoning that warrants and earns the lived affect"),
        "counterIllusion" to Schema.string("Distinction against mere rationalization or dogma")
      )
    )

    val config = generationConfig {
      responseMimeType = "application/json"
      responseSchema = warrantSchema
      maxOutputTokens = 4096
      thinkingConfig = thinkingConfig {
        thinkingLevel = ThinkingLevel.LOW
      }
    }

    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = config
    )
  }

  fun sendMessage(
    userText: String,
    photoBitmap: Bitmap? = null,
    emitVoiceReply: Boolean = false,
    overrideSearchGrounding: Boolean? = null
  ) {
    if (userText.isBlank() && photoBitmap == null) return

    val promptText = if (userText.isBlank()) {
      "Analyze the empirical evidence in this image for the Earth-Sent Utopian Convention."
    } else {
      userText.trim()
    }
    val useSearch = overrideSearchGrounding ?: _searchGroundingEnabled.value

    val activeMode = _modelMode.value
    val userDisplayText = if (photoBitmap != null && activeMode == BriefingModelMode.GROK) {
      "$promptText\n(Note: attached image is analyzed in Presence / Gemini mode.)"
    } else {
      promptText
    }

    val currentList = _chatHistory.value.toMutableList()
    currentList.add(ChatMessage(role = "user", text = userDisplayText, provider = "user"))
    _chatHistory.value = currentList

    if (activeMode == BriefingModelMode.GROK && !GrokClient.isConfigured()) {
      _uiState.value = PresenceUiState.Error(GrokClient.missingKeyMessage())
      return
    }

    viewModelScope.launch {
      _uiState.value = PresenceUiState.Connecting
      val accumulatedText = StringBuilder()
      val groundingSources = linkedMapOf<String, GroundingSource>()
      val searchQueries = linkedSetOf<String>()

      try {
        val activeAxiomsSummary = activeWarrants.value
          .filter { it.isActive }
          .joinToString("\n") {
            "- [${it.affectName}] ${it.title}: ${it.philosophicalWarrant} (Anchor: ${it.empiricalAnchor})"
          }
          .ifBlank { "- None pinned yet. Evaluate directly from empirical evidence and lived civic dignity." }

        val recentMessages = _chatHistory.value.dropLast(1).takeLast(4)
        val recentContext = recentMessages.joinToString("\n") { msg ->
          val speaker = when {
            msg.role == "user" -> "Delegate"
            msg.provider == "grok" -> "Grok"
            else -> "Presence"
          }
          "$speaker: ${msg.text.take(400)}"
        }
        val grokHistory = recentMessages.map { msg ->
          (if (msg.role == "user") "user" else "assistant") to msg.text.take(600)
        }

        val groundingRule = when {
          activeMode == BriefingModelMode.GROK ->
            "- Be transparent about uncertainty and do not fabricate citations, links, or survey numbers."
          useSearch ->
            "- Use Google Search grounding and attribute viewpoints clearly to their retrieved sources early in your response."
          else ->
            "- Search grounding is OFF for fast, low-cost drafting. Be transparent about uncertainty and do not fabricate citations, links, or survey numbers."
        }

        val systemDirective = """
          You are the Global Consortium Project AI Presence—an impartial briefing assistant for an independent civic platform discussing presidential campaign concepts, 10+ fiscal and civic policy means (including a suggested tax raise capped at 10%, never above), and where global opinion is relevant.
          Philosophical foundation: Radical Empiricism (William James) and Phenomenological Realism.
          Core axiom: "More to warrant the affect, not effects of a warrant."
          Neutrality & Grounding Rules:
          - Remain strictly non-partisan and balanced when discussing politics, governance, or a presidential run.
          - Present multiple perspectives and real-world trade-offs (both supportive arguments and critical counterarguments).
          $groundingRule
          - Do not rank candidates, endorse a political campaign, or assign fictional scores/ratings to platforms or countries.
          - Keep replies brief by default (2–4 concise sentences or up to 3 short bullets) unless the user asks for full detail.
          - Speak clearly and constructively without hollow platitudes.
          Active Codex Warrants:
          $activeAxiomsSummary
          Recent Exchange:
          $recentContext
        """.trimIndent()

        when (activeMode) {
          BriefingModelMode.GROK -> {
            val grokResult = withTimeout(60_000L) {
              GrokClient.sendChat(
                systemPrompt = systemDirective,
                userMessage = promptText,
                recentHistory = grokHistory
              )
            }
            grokResult.onSuccess { grokText ->
              _uiState.value = PresenceUiState.Success(grokText)
              val updated = _chatHistory.value.toMutableList()
              updated.add(
                ChatMessage(
                  role = "presence",
                  text = grokText,
                  provider = "grok"
                )
              )
              _chatHistory.value = updated
              if (emitVoiceReply) {
                _latestVoiceReplyEvent.value = System.currentTimeMillis() to grokText
              }
            }.onFailure { err ->
              _uiState.value = PresenceUiState.Error(err.localizedMessage ?: "Grok request failed.")
            }
          }

          BriefingModelMode.GEMINI -> {
            val finalResponse = runGeminiStream(
              systemDirective = systemDirective,
              promptText = promptText,
              photoBitmap = photoBitmap,
              useSearch = useSearch,
              accumulatedText = accumulatedText,
              groundingSources = groundingSources,
              searchQueries = searchQueries
            )
            if (finalResponse.isNotBlank()) {
              _uiState.value = PresenceUiState.Success(finalResponse)
              val updated = _chatHistory.value.toMutableList()
              updated.add(
                ChatMessage(
                  role = "presence",
                  text = finalResponse,
                  sources = groundingSources.values.toList(),
                  searchQueries = searchQueries.toList(),
                  provider = "presence",
                  isFastMode = !useSearch
                )
              )
              _chatHistory.value = updated
              if (emitVoiceReply) {
                _latestVoiceReplyEvent.value = System.currentTimeMillis() to finalResponse
              }
            } else {
              _uiState.value = PresenceUiState.Error("The Presence returned an empty transmission.")
            }
          }

          BriefingModelMode.BOTH -> {
            var geminiFinal = ""
            val grokOutcome = coroutineScope {
              val grokDeferred = async {
                if (!GrokClient.isConfigured()) {
                  Result.failure<String>(IllegalStateException(GrokClient.missingKeyMessage()))
                } else {
                  withTimeout(60_000L) {
                    GrokClient.sendChat(
                      systemPrompt = systemDirective,
                      userMessage = promptText,
                      recentHistory = grokHistory
                    )
                  }
                }
              }

              geminiFinal = runGeminiStream(
                systemDirective = systemDirective,
                promptText = promptText,
                photoBitmap = photoBitmap,
                useSearch = useSearch,
                accumulatedText = accumulatedText,
                groundingSources = groundingSources,
                searchQueries = searchQueries
              )

              if (geminiFinal.isNotBlank()) {
                val updated = _chatHistory.value.toMutableList()
                updated.add(
                  ChatMessage(
                    role = "presence",
                    text = geminiFinal,
                    sources = groundingSources.values.toList(),
                    searchQueries = searchQueries.toList(),
                    provider = "presence",
                    isFastMode = !useSearch
                  )
                )
                _chatHistory.value = updated
                if (emitVoiceReply) {
                  _latestVoiceReplyEvent.value = System.currentTimeMillis() to geminiFinal
                }
              }

              grokDeferred.await()
            }

            grokOutcome.onSuccess { grokText ->
              val updated = _chatHistory.value.toMutableList()
              updated.add(
                ChatMessage(
                  role = "presence",
                  text = grokText,
                  provider = "grok"
                )
              )
              _chatHistory.value = updated
              _uiState.value = PresenceUiState.Success(
                geminiFinal.ifBlank { grokText }
              )
            }.onFailure { err ->
              _uiState.value = PresenceUiState.Error(
                "Grok unavailable: ${err.localizedMessage ?: "Request failed."}"
              )
            }
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Presence dialogue failed", e)
        _uiState.value = PresenceUiState.Error(e.localizedMessage ?: "Connection interrupted.")
      }
    }
  }

  private suspend fun runGeminiStream(
    systemDirective: String,
    promptText: String,
    photoBitmap: Bitmap?,
    useSearch: Boolean,
    accumulatedText: StringBuilder,
    groundingSources: MutableMap<String, GroundingSource>,
    searchQueries: MutableSet<String>
  ): String {
    val activeModel = if (useSearch) conversationalModel else fastConversationalModel
    withTimeout(60_000L) {
      val promptContent = content {
        text("$systemDirective\n\nDelegate Inquiry: $promptText")
        if (photoBitmap != null) {
          image(photoBitmap)
        }
      }

      activeModel.generateContentStream(promptContent).collect { chunk ->
        val token = chunk.text.orEmpty()
        accumulatedText.append(token)

        if (useSearch) {
          chunk.candidates.firstOrNull()?.groundingMetadata?.let { metadata ->
            metadata.webSearchQueries.forEach { query ->
              if (query.isNotBlank()) searchQueries.add(query)
            }
            metadata.groundingChunks.forEach { groundingChunk ->
              val web = groundingChunk.web
              val uri = web?.uri
              if (!uri.isNullOrBlank()) {
                val domain = web.domain.orEmpty()
                val title = web.title.orEmpty()
                groundingSources[uri] = GroundingSource(
                  title = title.ifBlank { domain.ifBlank { "Empirical Source" } },
                  uri = uri,
                  domain = domain
                )
              }
            }
          }
        }

        _uiState.value = PresenceUiState.Streaming(accumulatedText.toString())
      }
    }
    return accumulatedText.toString().trim()
  }

  fun generateExecutiveBriefing() {
    sendMessage(
      userText = "Prepare a balanced Executive Convention Briefing examining a suggested tax raise capped at 10% (never above) and 10+ civic means across Governance, Fiscal Policy, Ecology, and Empirical Ethics. Attribute real-world perspectives to sources, highlight key trade-offs, and conclude with 2 open questions for the Forum.",
      overrideSearchGrounding = true
    )
  }

  fun generateGlobalPerspectivesBriefing() {
    sendMessage(
      userText = "Summarize how global public opinion, economists, and international policy observers view a presidential campaign platform centered on a suggested tax raise capped at 10% (never above) and open global consultation. Attribute each viewpoint clearly to retrieved sources, include both arguments in favor and major criticisms/trade-offs, and avoid rankings or endorsements.",
      overrideSearchGrounding = true
    )
  }

  fun publishLastBriefingToChambers(
    sector: String,
    customTitle: String,
    warrantRef: String? = null,
    onSuccess: () -> Unit = {}
  ) {
    if (!repository.isSignedIn()) return
    val latestPresence = _chatHistory.value.lastOrNull { it.role == "presence" } ?: return
    val defaultPrefix = if (latestPresence.provider == "grok") "Grok Briefing" else "Presence Briefing"
    val finalTitle = customTitle.trim().ifBlank { "$defaultPrefix: $sector" }

    viewModelScope.launch {
      try {
        withContext(Dispatchers.IO) {
          repository.postDispatch(
            sector = sector,
            title = finalTitle,
            body = latestPresence.text,
            warrantRef = warrantRef
          )
        }
        _publishStatus.value = "Published briefing to $sector chamber."
        onSuccess()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to publish briefing", e)
        _publishStatus.value = "Could not publish: ${e.localizedMessage ?: "Permission or network error"}"
      }
    }
  }

  fun clearPublishStatus() {
    _publishStatus.value = null
  }

  fun clearVoiceReplyEvent() {
    _latestVoiceReplyEvent.value = null
  }

  fun distillWarrantFromLastExchange() {
    val lastModelMsg = _chatHistory.value.lastOrNull { it.role == "presence" }?.text ?: return
    val lastUserMsg = _chatHistory.value.lastOrNull { it.role == "user" }?.text ?: ""

    viewModelScope.launch {
      _uiState.value = PresenceUiState.Connecting
      try {
        val prompt = """
          Analyze this exchange and extract an empirical philosophical warrant that bridges observed data to lived affect:
          User query: $lastUserMsg
          Presence response: $lastModelMsg
        """.trimIndent()

        val response = withTimeout(60_000L) {
          structuredWarrantModel.generateContent(prompt)
        }

        val jsonString = response.text ?: error("Empty structured response")
        val json = JSONObject(jsonString)

        val draft = DistilledWarrantDraft(
          title = json.optString("title", "10% Fiscal Equilibrium"),
          affectName = json.optString("affectName", "Solidarity"),
          empiricalAnchor = json.optString("empiricalAnchor", "Tax yield funded essential public networks."),
          philosophicalWarrant = json.optString("philosophicalWarrant", "Civic trust is earned through reciprocal material security."),
          counterIllusion = json.optString("counterIllusion", "Not blind compliance, but proven mutual benefit.")
        )
        _draftWarrant.value = draft
        _uiState.value = PresenceUiState.Idle
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to distill warrant", e)
        _uiState.value = PresenceUiState.Error("Could not distill warrant: ${e.localizedMessage}")
      }
    }
  }

  fun dismissDraftWarrant() {
    _draftWarrant.value = null
  }

  fun saveDraftWarrant(draft: DistilledWarrantDraft, onSaved: () -> Unit = {}) {
    if (!repository.isSignedIn()) return
    viewModelScope.launch {
      try {
        withContext(Dispatchers.IO) {
          repository.createWarrant(
            title = draft.title,
            affectName = draft.affectName,
            empiricalAnchor = draft.empiricalAnchor,
            philosophicalWarrant = draft.philosophicalWarrant,
            counterIllusion = draft.counterIllusion,
            isActive = true
          )
        }
        _draftWarrant.value = null
        onSaved()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to save warrant", e)
        _publishStatus.value = "Failed to save warrant: ${e.localizedMessage}"
      }
    }
  }
}
