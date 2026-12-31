package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.crucible.BASE_FORGE_RATE_PERCENT
import com.example.data.crucible.BASE_FORGE_TEMP_C
import com.example.data.crucible.CrucibleAnvilAudio
import com.example.data.crucible.CrucibleForgeCatalog
import com.example.data.crucible.DEFAULT_BEGAN_DATE_KEY
import com.example.data.crucible.ForgeArchiveState
import com.example.data.crucible.ForgeCard
import com.example.data.crucible.ForgeDomain
import com.example.data.crucible.ForgePreview
import com.example.data.crucible.ForgeScar
import com.example.data.crucible.HatchedMythEgg
import com.example.data.crucible.MAX_ANVIL_CARDS
import com.example.data.crucible.MAX_FORGE_TEMP_C
import com.example.data.crucible.MIN_ANVIL_CARDS
import com.example.data.crucible.MIN_FORGE_TEMP_C
import com.example.data.crucible.MythEggState
import com.example.data.crucible.MythEggTier
import com.example.data.crucible.ProjectedMythEgg
import com.example.data.crucible.STARTER_EGG_COUNT
import com.example.data.crucible.STARTER_HAND_SIZE
import com.example.data.crucible.bonusShardCountForTier
import com.example.data.crucible.daysBetweenDateKeys
import com.example.data.crucible.domainOrFallback
import com.example.data.crucible.evaluateMythEggResult
import com.example.data.crucible.mythEggTierOrFallback
import com.example.data.crucible.pickMythRelic
import com.example.data.crucible.pickThermalEssence
import com.example.data.crucible.tierOrFallback
import com.example.data.crucible.todayDateKey
import com.example.data.crucible.veinBonusForTier
import com.example.data.crucible.verdictColorOrFallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.roundToInt

private const val PREFS_NAME = "crucible_forge_archive_v1"
private const val KEY_ARCHIVE_JSON = "archive_state_json"
private const val KEY_MYTH_EGGS_JSON = "myth_eggs_state_json"
private const val KEY_AUDIO_MUTED = "audio_muted"

/**
 * Owns the blackened living anvil and the irreversible Archive of Consequence.
 * Once a scar is struck it is persisted locally with no delete or undo path.
 */
class CrucibleForgeViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _archive = MutableStateFlow(loadArchive())
  val archive: StateFlow<ForgeArchiveState> = _archive.asStateFlow()

  private val _anvilCards = MutableStateFlow<List<ForgeCard>>(emptyList())
  val anvilCards: StateFlow<List<ForgeCard>> = _anvilCards.asStateFlow()

  private val _dealtHand = MutableStateFlow<List<ForgeCard>>(
    CrucibleForgeCatalog.drawHand(count = STARTER_HAND_SIZE)
  )
  val dealtHand: StateFlow<List<ForgeCard>> = _dealtHand.asStateFlow()

  private val _mythEggs = MutableStateFlow(loadMythEggs())
  val mythEggs: StateFlow<MythEggState> = _mythEggs.asStateFlow()

  private val _lastHatchEvent = MutableStateFlow<Pair<Long, HatchedMythEgg>?>(null)
  val lastHatchEvent: StateFlow<Pair<Long, HatchedMythEgg>?> = _lastHatchEvent.asStateFlow()

  private val _domainFilter = MutableStateFlow<ForgeDomain?>(null)
  val domainFilter: StateFlow<ForgeDomain?> = _domainFilter.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _vaultMode = MutableStateFlow(0) // 0: Drawn Hand (9+), 1: Browse 1,680 Archive
  val vaultMode: StateFlow<Int> = _vaultMode.asStateFlow()

  private val _audioMuted = MutableStateFlow(prefs.getBoolean(KEY_AUDIO_MUTED, false).also {
    CrucibleAnvilAudio.isMuted = it
  })
  val audioMuted: StateFlow<Boolean> = _audioMuted.asStateFlow()

  // Emits (eventTimestamp, struckScar) for spark burst animation + subtle toast/banner
  private val _lastStrikeEvent = MutableStateFlow<Pair<Long, ForgeScar>?>(null)
  val lastStrikeEvent: StateFlow<Pair<Long, ForgeScar>?> = _lastStrikeEvent.asStateFlow()

  val projectedEgg: StateFlow<ProjectedMythEgg> = combine(_mythEggs, _archive) { eggState, arch ->
    evaluateMythEggResult(
      state = eggState,
      todayKey = todayDateKey(),
      forgeTempC = arch.temperatureC
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = evaluateMythEggResult(_mythEggs.value, todayDateKey(), _archive.value.temperatureC)
  )

  val canClaimDailyEgg: StateFlow<Boolean> = combine(_mythEggs, _archive) { eggState, _ ->
    eggState.lastClaimDateKey != todayDateKey()
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = _mythEggs.value.lastClaimDateKey != todayDateKey()
  )

  val forgePreview: StateFlow<ForgePreview?> = combine(_anvilCards, _archive) { cards, state ->
    CrucibleForgeCatalog.previewCombination(
      selectedCards = cards,
      currentTempC = state.temperatureC,
      currentRatePercent = state.currentRatePercent
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = null
  )

  fun setDomainFilter(domain: ForgeDomain?) {
    _domainFilter.value = domain
    if (domain != null && _vaultMode.value == 0) {
      _vaultMode.value = 1
    }
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
    if (query.isNotBlank() && _vaultMode.value == 0) {
      _vaultMode.value = 1
    }
  }

  fun setVaultMode(mode: Int) {
    _vaultMode.value = mode
  }

  fun toggleAudioMuted() {
    val next = !_audioMuted.value
    _audioMuted.value = next
    CrucibleAnvilAudio.isMuted = next
    prefs.edit().putBoolean(KEY_AUDIO_MUTED, next).apply()
  }

  fun dealFreshHand() {
    val activeIds = _anvilCards.value.mapTo(mutableSetOf()) { it.id }
    _dealtHand.value = CrucibleForgeCatalog.drawHand(count = STARTER_HAND_SIZE, excludeIds = activeIds)
    _vaultMode.value = 0
  }

  fun clearLastHatchEvent() {
    _lastHatchEvent.value = null
  }

  /**
   * Claims today's single Myth Egg and tracks daily streak vs missed-day decay
   * relative to the persistent 10/31 began state.
   */
  fun claimDailyMythEgg(): Boolean {
    val today = todayDateKey()
    val state = _mythEggs.value
    if (state.lastClaimDateKey == today) return false

    val gapDays = if (state.lastClaimDateKey == null) 0
    else (daysBetweenDateKeys(state.lastClaimDateKey, today) - 1).coerceAtLeast(0)

    val newStreak = when {
      state.lastClaimDateKey == null -> 1
      gapDays == 0 -> state.currentStreakDays + 1
      else -> 1
    }
    val updated = state.copy(
      availableEggs = state.availableEggs + 1,
      totalEggsClaimed = state.totalEggsClaimed + 1,
      lastClaimDateKey = today,
      currentStreakDays = newStreak,
      longestStreakDays = maxOf(state.longestStreakDays, newStreak),
      totalMissedDays = state.totalMissedDays + gapDays
    )
    _mythEggs.value = updated
    persistMythEggs(updated)
    CrucibleAnvilAudio.playShardTap(newStreak.coerceAtMost(12))
    return true
  }

  /**
   * Locks in the delegate's guess for today's hatch tier.
   * Exact matches score +250 Oracle points on hatch; 1-tier off scores +75.
   */
  fun lockDailyGuess(tier: MythEggTier) {
    val today = todayDateKey()
    val updated = _mythEggs.value.copy(
      guessedDateKey = today,
      guessedTier = tier
    )
    _mythEggs.value = updated
    persistMythEggs(updated)
    CrucibleAnvilAudio.playShardTap(5)
  }

  /**
   * Hatches one available Myth Egg yielding multiple rewards:
   * 1–3 Shards (placed straight into Hand), a Relic, Thermal Essence, Vein Bonus,
   * and Oracle Guess scoring against today's locked call.
   */
  fun hatchMythEgg(): HatchedMythEgg? {
    val state = _mythEggs.value
    if (state.availableEggs <= 0) return null
    val today = todayDateKey()
    val arch = _archive.value
    val projection = evaluateMythEggResult(
      state = state,
      todayKey = today,
      forgeTempC = arch.temperatureC
    )

    val existingIds = _dealtHand.value.mapTo(mutableSetOf()) { it.id }
    val pool = when (projection.tier) {
      MythEggTier.SOLAR_MYTHIC -> CrucibleForgeCatalog.allCards.filter {
        it.id !in existingIds && (it.domain == ForgeDomain.STEWARDSHIP || it.domain == ForgeDomain.FISCAL || it.form == "Audit")
      }
      MythEggTier.GILDED_FABLE -> CrucibleForgeCatalog.allCards.filter {
        it.id !in existingIds && (it.domain == ForgeDomain.ECOLOGY || it.domain == ForgeDomain.CIVIC || it.domain == ForgeDomain.CULTURE)
      }
      else -> CrucibleForgeCatalog.allCards.filterNot { it.id in existingIds }
    }.ifEmpty { CrucibleForgeCatalog.allCards }

    val seedIdx = ((state.hatchedEggs.size + 1) * 37 + projection.valueScore + projection.daysSinceBegan) % pool.size
    val awardedPrimary = pool[seedIdx.coerceIn(0, pool.lastIndex)]

    // Draw bonus secondary shards scaled by tier (Solar Mythic = 3 total, Gilded/Ember = 2 total)
    val bonusCount = bonusShardCountForTier(projection.tier)
    val fallbackPool = CrucibleForgeCatalog.allCards.filter { it.id != awardedPrimary.id && it.id !in existingIds }
    val bonusShards = mutableListOf<ForgeCard>()
    for (b in 0 until bonusCount) {
      if (fallbackPool.isEmpty()) break
      val pick = fallbackPool[(seedIdx + (b + 1) * 53) % fallbackPool.size]
      if (bonusShards.none { it.id == pick.id }) bonusShards.add(pick)
    }

    val relic = pickMythRelic(projection.tier, state.hatchedEggs.size + 1)
    val (essenceLabel, essenceTempDelta) = pickThermalEssence(projection.tier)
    val veinBonus = veinBonusForTier(projection.tier)

    // Evaluate locked daily Oracle Guess if set for today
    val lockedGuess = if (state.guessedDateKey == today) state.guessedTier else null
    val (oracleOutcome, oracleBonus, isExact) = if (lockedGuess != null) {
      val diff = kotlin.math.abs(lockedGuess.ordinal - projection.tier.ordinal)
      when (diff) {
        0 -> Triple("ORACLE HIT (+250)", 250, true)
        1 -> Triple("CLOSE CALL (+75)", 75, false)
        else -> Triple("MISSED (called ${lockedGuess.label})", 0, false)
      }
    } else {
      Triple(null, 0, false)
    }

    val note = when (projection.tier) {
      MythEggTier.SOLAR_MYTHIC -> "Unbroken heat yielded 3 shards, a mythic relic, and pure quench."
      MythEggTier.GILDED_FABLE -> "Steady attendance delivered 2 shards, a relic, and gold temper."
      MythEggTier.EMBER_RELIC -> "Moderate heat hatched 2 shards and a steady ember relic."
      MythEggTier.ASH_BOUND -> "Missed streak days cooled the hatch to 1 shard and ash relic."
      MythEggTier.CRACKED_HOLLOW -> "Long streak loss cracked the shell into 1 shard and a flare."
    }

    val hatched = HatchedMythEgg(
      eggNumber = state.hatchedEggs.size + 1,
      tier = projection.tier,
      integrityPercent = projection.integrityPercent,
      valueScore = projection.valueScore + oracleBonus,
      streakAtHatch = state.currentStreakDays,
      missedDaysAtHatch = projection.effectiveMissedDays,
      daysSinceBegan = projection.daysSinceBegan,
      shardAwardedId = awardedPrimary.id,
      shardAwardedCode = awardedPrimary.code,
      shardAwardedTitle = awardedPrimary.title,
      hatchedDateKey = today,
      note = note,
      extraShardLabels = bonusShards.map { "${it.code} ${it.form}" },
      relicName = relic,
      thermalEssenceLabel = essenceLabel,
      veinBonusMillions = veinBonus,
      oracleGuessTier = lockedGuess,
      oracleOutcome = oracleOutcome,
      oracleBonusPoints = oracleBonus
    )

    val updatedEggs = state.copy(
      availableEggs = state.availableEggs - 1,
      hatchedEggs = listOf(hatched) + state.hatchedEggs,
      exactGuesses = state.exactGuesses + if (isExact) 1 else 0,
      totalGuesses = state.totalGuesses + if (lockedGuess != null) 1 else 0,
      oraclePoints = state.oraclePoints + oracleBonus
    )
    _mythEggs.value = updatedEggs
    persistMythEggs(updatedEggs)

    // Apply thermal essence & allocation vein bonus directly into the living Crucible Archive
    val updatedArchive = arch.copy(
      temperatureC = (arch.temperatureC + essenceTempDelta).coerceIn(MIN_FORGE_TEMP_C, MAX_FORGE_TEMP_C),
      totalFundVeinsMillions = ((arch.totalFundVeinsMillions + veinBonus) * 10.0).roundToInt() / 10.0
    )
    _archive.value = updatedArchive
    persistArchive(updatedArchive)

    // Place all newly hatched shards at the front of the active hand for immediate forging.
    val newCards = (listOf(awardedPrimary) + bonusShards)
      .filter { candidate -> _dealtHand.value.none { it.id == candidate.id } }
    if (newCards.isNotEmpty()) {
      _dealtHand.value = newCards + _dealtHand.value
    }
    _vaultMode.value = 0
    _lastHatchEvent.value = System.currentTimeMillis() to hatched
    CrucibleAnvilAudio.playShardTap(
      when (projection.tier) {
        MythEggTier.SOLAR_MYTHIC -> 12
        MythEggTier.GILDED_FABLE -> 9
        MythEggTier.EMBER_RELIC -> 6
        MythEggTier.ASH_BOUND -> 3
        MythEggTier.CRACKED_HOLLOW -> 1
      }
    )
    return hatched
  }

  fun toggleCardOnAnvil(card: ForgeCard): Boolean {
    val current = _anvilCards.value
    val exists = current.any { it.id == card.id }
    return if (exists) {
      _anvilCards.value = current.filterNot { it.id == card.id }
      CrucibleAnvilAudio.playShardTap(current.size - 1)
      true
    } else if (current.size < MAX_ANVIL_CARDS) {
      _anvilCards.value = current + card
      CrucibleAnvilAudio.playShardTap(current.size + 1)
      true
    } else {
      false
    }
  }

  fun clearAnvil() {
    _anvilCards.value = emptyList()
  }

  fun clearLastStrikeEvent() {
    _lastStrikeEvent.value = null
  }

  /**
   * Irreversibly burns the active shard combination onto the Crucible Ledger.
   * Updates forge temperature, clamped 0%-10% rate, and glowing domain veins permanently.
   */
  fun strikeAnvil(): ForgeScar? {
    val cards = _anvilCards.value
    if (cards.size < MIN_ANVIL_CARDS) return null
    val state = _archive.value
    val preview = CrucibleForgeCatalog.previewCombination(
      selectedCards = cards,
      currentTempC = state.temperatureC,
      currentRatePercent = state.currentRatePercent
    ) ?: return null

    val scarNumber = state.scars.size + 1
    val scarCode = String.format(Locale.US, "SCAR-%04d", scarNumber)

    // Accumulate domain allocation veins
    val perDomain = linkedMapOf<String, Double>()
    cards.forEach { card ->
      val key = card.domain.name
      perDomain[key] = ((perDomain[key] ?: 0.0) + card.fundDeltaMillions)
        .let { (it * 10.0).roundToInt() / 10.0 }
    }

    val updatedDomainTotals = state.domainVeinTotals.toMutableMap()
    perDomain.forEach { (domainKey, delta) ->
      val next = (updatedDomainTotals[domainKey] ?: 0.0) + delta
      updatedDomainTotals[domainKey] = (next * 10.0).roundToInt() / 10.0
    }

    val scar = ForgeScar(
      scarNumber = scarNumber,
      scarCode = scarCode,
      alloyName = preview.projectedName,
      tier = preview.tier,
      verdict = preview.projectedVerdict,
      cardIds = cards.map { it.id },
      cardTitles = cards.map { it.title },
      dominantDomain = preview.dominantDomain,
      domainDeltas = perDomain,
      rateBeforePercent = state.currentRatePercent,
      rateAfterPercent = preview.projectedRatePercent,
      rateDeltaApplied = preview.rateDelta,
      fundDeltaMillions = preview.projectedFundDelta,
      tempBeforeC = state.temperatureC,
      tempAfterC = preview.projectedHeatAfterC,
      inscription = CrucibleForgeCatalog.buildInscription(preview, cards),
      forgedAtMs = System.currentTimeMillis()
    )

    val newArchive = ForgeArchiveState(
      temperatureC = preview.projectedHeatAfterC,
      currentRatePercent = preview.projectedRatePercent,
      totalFundVeinsMillions = ((state.totalFundVeinsMillions + preview.projectedFundDelta) * 10.0).roundToInt() / 10.0,
      domainVeinTotals = updatedDomainTotals,
      scars = listOf(scar) + state.scars
    )

    _archive.value = newArchive
    persistArchive(newArchive)
    CrucibleAnvilAudio.playAnvilStrike(cards.size, preview.projectedVerdict)
    _anvilCards.value = emptyList()
    // Refresh hand so the next forging starts from fresh embers.
    _dealtHand.value = CrucibleForgeCatalog.drawHand(count = STARTER_HAND_SIZE)
    _lastStrikeEvent.value = System.currentTimeMillis() to scar
    return scar
  }

  fun filteredVaultCards(domain: ForgeDomain?, query: String): List<ForgeCard> {
    val q = query.trim().lowercase(Locale.ROOT)
    return CrucibleForgeCatalog.allCards.filter { card ->
      (domain == null || card.domain == domain) &&
        (q.isEmpty() ||
          card.code.lowercase(Locale.ROOT).contains(q) ||
          card.title.lowercase(Locale.ROOT).contains(q) ||
          card.form.lowercase(Locale.ROOT).contains(q) ||
          card.epigram.lowercase(Locale.ROOT).contains(q))
    }
  }

  fun buildScarShareText(scar: ForgeScar): String {
    val rSign = if (scar.rateDeltaApplied >= 0) "+" else ""
    val fSign = if (scar.fundDeltaMillions >= 0) "+" else ""
    val shards = scar.cardTitles.joinToString("\n") { "- $it" }
    return buildString {
      append("${scar.scarCode} · ${scar.alloyName} [${scar.verdict.label}]\n")
      append("Tier: ${scar.tier.label} (${scar.cardIds.size} shards)\n")
      append("Temp: ${scar.tempBeforeC}°C → ${scar.tempAfterC}°C\n")
      append("Rate: ${fmt1(scar.rateBeforePercent)}% → ${fmt1(scar.rateAfterPercent)}% ($rSign${fmt1(scar.rateDeltaApplied)}%)\n")
      append("Allocation Vein: $fSign${fmt1(scar.fundDeltaMillions)}M\n")
      append("\n${scar.inscription}\n")
      append("\nForged Shards:\n$shards")
    }
  }

  private fun persistArchive(state: ForgeArchiveState) {
    val root = JSONObject().apply {
      put("temperatureC", state.temperatureC)
      put("currentRatePercent", state.currentRatePercent)
      put("totalFundVeinsMillions", state.totalFundVeinsMillions)
      val totalsObj = JSONObject()
      state.domainVeinTotals.forEach { (k, v) -> totalsObj.put(k, v) }
      put("domainVeinTotals", totalsObj)
      val scarsArr = JSONArray()
      state.scars.forEach { s ->
        val obj = JSONObject().apply {
          put("scarNumber", s.scarNumber)
          put("scarCode", s.scarCode)
          put("alloyName", s.alloyName)
          put("tier", s.tier.name)
          put("verdict", s.verdict.name)
          put("cardIds", JSONArray(s.cardIds))
          put("cardTitles", JSONArray(s.cardTitles))
          put("dominantDomain", s.dominantDomain.name)
          val domObj = JSONObject()
          s.domainDeltas.forEach { (k, v) -> domObj.put(k, v) }
          put("domainDeltas", domObj)
          put("rateBeforePercent", s.rateBeforePercent)
          put("rateAfterPercent", s.rateAfterPercent)
          put("rateDeltaApplied", s.rateDeltaApplied)
          put("fundDeltaMillions", s.fundDeltaMillions)
          put("tempBeforeC", s.tempBeforeC)
          put("tempAfterC", s.tempAfterC)
          put("inscription", s.inscription)
          put("forgedAtMs", s.forgedAtMs)
        }
        scarsArr.put(obj)
      }
      put("scars", scarsArr)
    }
    prefs.edit().putString(KEY_ARCHIVE_JSON, root.toString()).apply()
  }

  private fun loadArchive(): ForgeArchiveState {
    val raw = prefs.getString(KEY_ARCHIVE_JSON, null) ?: return ForgeArchiveState()
    return try {
      val root = JSONObject(raw)
      val totals = mutableMapOf<String, Double>()
      root.optJSONObject("domainVeinTotals")?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          totals[k] = obj.optDouble(k, 0.0)
        }
      }
      val scars = mutableListOf<ForgeScar>()
      val arr = root.optJSONArray("scars") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val idsArr = o.optJSONArray("cardIds") ?: JSONArray()
        val ids = (0 until idsArr.length()).map { idsArr.getInt(it) }
        val titlesArr = o.optJSONArray("cardTitles") ?: JSONArray()
        val titles = (0 until titlesArr.length()).map { titlesArr.getString(it) }
        val deltas = mutableMapOf<String, Double>()
        o.optJSONObject("domainDeltas")?.let { dObj ->
          val dKeys = dObj.keys()
          while (dKeys.hasNext()) {
            val k = dKeys.next()
            deltas[k] = dObj.optDouble(k, 0.0)
          }
        }
        scars.add(
          ForgeScar(
            scarNumber = o.optInt("scarNumber", i + 1),
            scarCode = o.optString("scarCode", String.format(Locale.US, "SCAR-%04d", i + 1)),
            alloyName = o.optString("alloyName", "Forged Alloy"),
            tier = tierOrFallback(o.optString("tier")),
            verdict = verdictColorOrFallback(o.optString("verdict")),
            cardIds = ids,
            cardTitles = titles,
            dominantDomain = domainOrFallback(o.optString("dominantDomain")),
            domainDeltas = deltas,
            rateBeforePercent = o.optDouble("rateBeforePercent", BASE_FORGE_RATE_PERCENT),
            rateAfterPercent = o.optDouble("rateAfterPercent", BASE_FORGE_RATE_PERCENT),
            rateDeltaApplied = o.optDouble("rateDeltaApplied", 0.0),
            fundDeltaMillions = o.optDouble("fundDeltaMillions", 0.0),
            tempBeforeC = o.optInt("tempBeforeC", BASE_FORGE_TEMP_C),
            tempAfterC = o.optInt("tempAfterC", BASE_FORGE_TEMP_C),
            inscription = o.optString("inscription", ""),
            forgedAtMs = o.optLong("forgedAtMs", System.currentTimeMillis())
          )
        )
      }
      ForgeArchiveState(
        temperatureC = root.optInt("temperatureC", BASE_FORGE_TEMP_C),
        currentRatePercent = root.optDouble("currentRatePercent", BASE_FORGE_RATE_PERCENT),
        totalFundVeinsMillions = root.optDouble("totalFundVeinsMillions", 0.0),
        domainVeinTotals = totals,
        scars = scars
      )
    } catch (_: Exception) {
      ForgeArchiveState()
    }
  }

  private fun persistMythEggs(state: MythEggState) {
    val root = JSONObject().apply {
      put("beganDateKey", state.beganDateKey)
      put("availableEggs", state.availableEggs)
      put("totalEggsClaimed", state.totalEggsClaimed)
      if (state.lastClaimDateKey != null) put("lastClaimDateKey", state.lastClaimDateKey)
      put("currentStreakDays", state.currentStreakDays)
      put("longestStreakDays", state.longestStreakDays)
      put("totalMissedDays", state.totalMissedDays)
      if (state.guessedDateKey != null) put("guessedDateKey", state.guessedDateKey)
      if (state.guessedTier != null) put("guessedTier", state.guessedTier.name)
      put("exactGuesses", state.exactGuesses)
      put("totalGuesses", state.totalGuesses)
      put("oraclePoints", state.oraclePoints)
      val arr = JSONArray()
      state.hatchedEggs.forEach { h ->
        arr.put(
          JSONObject().apply {
            put("eggNumber", h.eggNumber)
            put("tier", h.tier.name)
            put("integrityPercent", h.integrityPercent)
            put("valueScore", h.valueScore)
            put("streakAtHatch", h.streakAtHatch)
            put("missedDaysAtHatch", h.missedDaysAtHatch)
            put("daysSinceBegan", h.daysSinceBegan)
            put("shardAwardedId", h.shardAwardedId)
            put("shardAwardedCode", h.shardAwardedCode)
            put("shardAwardedTitle", h.shardAwardedTitle)
            put("hatchedDateKey", h.hatchedDateKey)
            put("note", h.note)
            put("extraShardLabels", JSONArray(h.extraShardLabels))
            put("relicName", h.relicName)
            put("thermalEssenceLabel", h.thermalEssenceLabel)
            put("veinBonusMillions", h.veinBonusMillions)
            if (h.oracleGuessTier != null) put("oracleGuessTier", h.oracleGuessTier.name)
            if (h.oracleOutcome != null) put("oracleOutcome", h.oracleOutcome)
            put("oracleBonusPoints", h.oracleBonusPoints)
          }
        )
      }
      put("hatchedEggs", arr)
    }
    prefs.edit().putString(KEY_MYTH_EGGS_JSON, root.toString()).apply()
  }

  private fun loadMythEggs(): MythEggState {
    val raw = prefs.getString(KEY_MYTH_EGGS_JSON, null)
      ?: return MythEggState(
        beganDateKey = DEFAULT_BEGAN_DATE_KEY,
        availableEggs = STARTER_EGG_COUNT
      )
    return try {
      val root = JSONObject(raw)
      val hatched = mutableListOf<HatchedMythEgg>()
      val arr = root.optJSONArray("hatchedEggs") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val extraArr = o.optJSONArray("extraShardLabels") ?: JSONArray()
        val extras = (0 until extraArr.length()).map { extraArr.getString(it) }
        val guessTierStr = o.optString("oracleGuessTier", "").takeIf { it.isNotBlank() }
        val outcomeStr = o.optString("oracleOutcome", "").takeIf { it.isNotBlank() }
        hatched.add(
          HatchedMythEgg(
            eggNumber = o.optInt("eggNumber", i + 1),
            tier = mythEggTierOrFallback(o.optString("tier")),
            integrityPercent = o.optInt("integrityPercent", 75),
            valueScore = o.optInt("valueScore", 300),
            streakAtHatch = o.optInt("streakAtHatch", 0),
            missedDaysAtHatch = o.optInt("missedDaysAtHatch", 0),
            daysSinceBegan = o.optInt("daysSinceBegan", 0),
            shardAwardedId = o.optInt("shardAwardedId", 1),
            shardAwardedCode = o.optString("shardAwardedCode", "#0001"),
            shardAwardedTitle = o.optString("shardAwardedTitle", "Myth Shard"),
            hatchedDateKey = o.optString("hatchedDateKey", todayDateKey()),
            note = o.optString("note", ""),
            extraShardLabels = extras,
            relicName = o.optString("relicName", "Ember Token"),
            thermalEssenceLabel = o.optString("thermalEssenceLabel", "+15°C Spark"),
            veinBonusMillions = o.optDouble("veinBonusMillions", 0.0),
            oracleGuessTier = guessTierStr?.let { mythEggTierOrFallback(it) },
            oracleOutcome = outcomeStr,
            oracleBonusPoints = o.optInt("oracleBonusPoints", 0)
          )
        )
      }
      val lastClaim = if (root.has("lastClaimDateKey") && !root.isNull("lastClaimDateKey")) {
        root.optString("lastClaimDateKey").takeIf { it.isNotBlank() }
      } else null
      val guessedDate = if (root.has("guessedDateKey") && !root.isNull("guessedDateKey")) {
        root.optString("guessedDateKey").takeIf { it.isNotBlank() }
      } else null
      val guessedTier = if (root.has("guessedTier") && !root.isNull("guessedTier")) {
        mythEggTierOrFallback(root.optString("guessedTier"))
      } else null

      MythEggState(
        beganDateKey = root.optString("beganDateKey", DEFAULT_BEGAN_DATE_KEY),
        availableEggs = root.optInt("availableEggs", STARTER_EGG_COUNT),
        totalEggsClaimed = root.optInt("totalEggsClaimed", 0),
        lastClaimDateKey = lastClaim,
        currentStreakDays = root.optInt("currentStreakDays", 0),
        longestStreakDays = root.optInt("longestStreakDays", 0),
        totalMissedDays = root.optInt("totalMissedDays", 0),
        hatchedEggs = hatched,
        guessedDateKey = guessedDate,
        guessedTier = guessedTier,
        exactGuesses = root.optInt("exactGuesses", 0),
        totalGuesses = root.optInt("totalGuesses", 0),
        oraclePoints = root.optInt("oraclePoints", 0)
      )
    } catch (_: Exception) {
      MythEggState(
        beganDateKey = DEFAULT_BEGAN_DATE_KEY,
        availableEggs = STARTER_EGG_COUNT
      )
    }
  }

  private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)
}
