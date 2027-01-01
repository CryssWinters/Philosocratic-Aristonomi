package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.crucible.BASE_FORGE_RATE_PERCENT
import com.example.data.crucible.BASE_FORGE_TEMP_C
import com.example.data.crucible.CardFragment
import com.example.data.crucible.CardFragmentPart
import com.example.data.crucible.calculateCauldronHeatGain
import com.example.data.crucible.CrucibleAnvilAudio
import com.example.data.crucible.CrucibleForgeCatalog
import com.example.data.crucible.DEFAULT_BEGAN_DATE_KEY
import com.example.data.crucible.ForgeArchiveState
import com.example.data.crucible.ForgeCard
import com.example.data.crucible.ForgeDomain
import com.example.data.crucible.ForgePreview
import com.example.data.crucible.ForgeScar
import com.example.data.crucible.ForgeVerdict
import com.example.data.crucible.HatchedMythEgg
import com.example.data.crucible.HatchlingCompanion
import com.example.data.crucible.MAX_ANVIL_CARDS
import com.example.data.crucible.MAX_FORGE_TEMP_C
import com.example.data.crucible.MAX_SAVED_OYSTERS
import com.example.data.crucible.MIN_ANVIL_CARDS
import com.example.data.crucible.MIN_FORGE_TEMP_C
import com.example.data.crucible.MythEggState
import com.example.data.crucible.MythEggTier
import com.example.data.crucible.OysterRitualState
import com.example.data.crucible.ProjectedMythEgg
import com.example.data.crucible.RitualDefenseTier
import com.example.data.crucible.RitualLogEntry
import com.example.data.crucible.STARTER_EGG_COUNT
import com.example.data.crucible.STARTER_HAND_SIZE
import com.example.data.crucible.TEMPERED_SWEET_SPOT_C
import com.example.data.crucible.bonusCardCountForTier
import com.example.data.crucible.buildResidualCard
import com.example.data.crucible.currentMonthKey
import com.example.data.crucible.daysBetweenDateKeys
import com.example.data.crucible.domainOrFallback
import com.example.data.crucible.evaluateMythEggResult
import com.example.data.crucible.hatchlingForEgg
import com.example.data.crucible.mythEggTierOrFallback
import com.example.data.crucible.pickMythRelic
import com.example.data.crucible.pickThermalEssence
import com.example.data.crucible.ritualTierOrFallback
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
private const val KEY_OYSTER_RITUAL_JSON = "oyster_ritual_state_json"
private const val KEY_AUDIO_MUTED = "audio_muted"
private const val KEY_INTRO_SCENE_SEEN = "crucible_intro_scene_seen"
private val legacyShardTerm = Regex("""\bshards?\b""", RegexOption.IGNORE_CASE)

private fun cardTerminology(value: String): String = legacyShardTerm.replace(value) { match ->
  val replacement = if (match.value.endsWith("s", ignoreCase = true)) "cards" else "card"
  if (match.value.firstOrNull()?.isUpperCase() == true) {
    replacement.replaceFirstChar { it.uppercase() }
  } else {
    replacement
  }
}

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
    _archive.value.residualCards + CrucibleForgeCatalog.drawHand(count = STARTER_HAND_SIZE)
  )
  val dealtHand: StateFlow<List<ForgeCard>> = _dealtHand.asStateFlow()

  private val _mythEggs = MutableStateFlow(loadMythEggs())
  val mythEggs: StateFlow<MythEggState> = _mythEggs.asStateFlow()

  private val _oysterRitual = MutableStateFlow(loadOysterRitual())
  val oysterRitual: StateFlow<OysterRitualState> = _oysterRitual.asStateFlow()

  private val _lastHatchEvent = MutableStateFlow<Pair<Long, HatchedMythEgg>?>(null)
  val lastHatchEvent: StateFlow<Pair<Long, HatchedMythEgg>?> = _lastHatchEvent.asStateFlow()

  private val _lastRitualEvent = MutableStateFlow<Pair<Long, RitualLogEntry>?>(null)
  val lastRitualEvent: StateFlow<Pair<Long, RitualLogEntry>?> = _lastRitualEvent.asStateFlow()

  private val _domainFilter = MutableStateFlow<ForgeDomain?>(null)
  val domainFilter: StateFlow<ForgeDomain?> = _domainFilter.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _vaultMode = MutableStateFlow(0) // 0: Drawn Hand (9+), 1: Browse full card archive
  val vaultMode: StateFlow<Int> = _vaultMode.asStateFlow()

  private val _audioMuted = MutableStateFlow(prefs.getBoolean(KEY_AUDIO_MUTED, false).also {
    CrucibleAnvilAudio.isMuted = it
  })
  val audioMuted: StateFlow<Boolean> = _audioMuted.asStateFlow()

  private val _hasSeenIntroScene = MutableStateFlow(prefs.getBoolean(KEY_INTRO_SCENE_SEEN, false))
  val hasSeenIntroScene: StateFlow<Boolean> = _hasSeenIntroScene.asStateFlow()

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

  val canClaimMonthlyOyster: StateFlow<Boolean> = combine(_oysterRitual, _archive) { oysterState, _ ->
    oysterState.lastClaimMonthKey != currentMonthKey() && oysterState.savedOysters < MAX_SAVED_OYSTERS
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = _oysterRitual.value.lastClaimMonthKey != currentMonthKey() &&
      _oysterRitual.value.savedOysters < MAX_SAVED_OYSTERS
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
    _dealtHand.value = _archive.value.residualCards +
      CrucibleForgeCatalog.drawHand(count = STARTER_HAND_SIZE, excludeIds = activeIds)
    _vaultMode.value = 0
  }

  fun clearLastHatchEvent() {
    _lastHatchEvent.value = null
  }

  fun clearLastRitualEvent() {
    _lastRitualEvent.value = null
  }

  fun markIntroSceneSeen() {
    if (_hasSeenIntroScene.value) return
    _hasSeenIntroScene.value = true
    prefs.edit().putBoolean(KEY_INTRO_SCENE_SEEN, true).apply()
    CrucibleAnvilAudio.playAnvilStrike(5, ForgeVerdict.TEMPERED)
  }

  /**
   * Claims this month's 1st-of-month Oyster of Concentrate.
   * Up to 3 months can be banked (3/3) to cast the strongest defense in the Ritual Room.
   */
  fun claimMonthlyOyster(): Boolean {
    val monthKey = currentMonthKey()
    val state = _oysterRitual.value
    if (state.lastClaimMonthKey == monthKey || state.savedOysters >= MAX_SAVED_OYSTERS) {
      return false
    }
    val nextCount = (state.savedOysters + 1).coerceAtMost(MAX_SAVED_OYSTERS)
    val updated = state.copy(
      savedOysters = nextCount,
      savedMonthKeys = (state.savedMonthKeys + monthKey).takeLast(MAX_SAVED_OYSTERS),
      lastClaimMonthKey = monthKey
    )
    _oysterRitual.value = updated
    persistOysterRitual(updated)
    CrucibleAnvilAudio.playCardTap(8 + nextCount)
    return true
  }

  /**
   * Spends 1, 2, or 3 banked Oysters of Concentrate inside the Ritual Room.
   * 3x Oysters (3 months saved) applies Sovereign Concentrate — the strongest defense.
   */
  fun performRitualDefense(oystersToSpend: Int): RitualLogEntry? {
    if (oystersToSpend !in 1..MAX_SAVED_OYSTERS) return null
    val state = _oysterRitual.value
    if (state.savedOysters < oystersToSpend) return null

    val tier = RitualDefenseTier.forCost(oystersToSpend)
    val arch = _archive.value
    val tempBefore = arch.temperatureC
    val tempAfter = when (tier) {
      RitualDefenseTier.SOVEREIGN_CONCENTRATE -> TEMPERED_SWEET_SPOT_C
      RitualDefenseTier.TEMPERED_AEGIS -> ((tempBefore + TEMPERED_SWEET_SPOT_C) / 2.0)
        .roundToInt()
        .coerceIn(MIN_FORGE_TEMP_C, MAX_FORGE_TEMP_C)
      RitualDefenseTier.NACRE_VEIL -> {
        val delta = (TEMPERED_SWEET_SPOT_C - tempBefore).coerceIn(-25, 25)
        (tempBefore + delta).coerceIn(MIN_FORGE_TEMP_C, MAX_FORGE_TEMP_C)
      }
    }

    val updatedTier = if (state.activeDefenseTier == null ||
      tier.oystersCost >= state.activeDefenseTier.oystersCost
    ) {
      tier
    } else {
      state.activeDefenseTier
    }
    val remainingMonths = if (state.savedMonthKeys.size > oystersToSpend) {
      state.savedMonthKeys.drop(oystersToSpend)
    } else {
      emptyList()
    }
    val note = when (tier) {
      RitualDefenseTier.SOVEREIGN_CONCENTRATE ->
        "Strongest Def applied: 7 ward charges, heat snapped $tempBefore°C → $tempAfter°C."
      RitualDefenseTier.TEMPERED_AEGIS ->
        "3 ward charges added; heat tempered $tempBefore°C → $tempAfter°C."
      RitualDefenseTier.NACRE_VEIL ->
        "1 ward charge raised; heat nudged $tempBefore°C → $tempAfter°C."
    }
    val entry = RitualLogEntry(
      entryNumber = state.ritualLog.size + 1,
      tier = tier,
      oystersSpent = oystersToSpend,
      dateKey = todayDateKey(),
      note = note
    )
    val updatedRitual = state.copy(
      savedOysters = state.savedOysters - oystersToSpend,
      savedMonthKeys = remainingMonths,
      activeDefenseTier = updatedTier,
      activeWardCharges = state.activeWardCharges + tier.wardCharges,
      ritualLog = listOf(entry) + state.ritualLog
    )
    _oysterRitual.value = updatedRitual
    persistOysterRitual(updatedRitual)

    val updatedArchive = arch.copy(temperatureC = tempAfter)
    _archive.value = updatedArchive
    persistArchive(updatedArchive)

    // Active hatchling gains Ritual progress permanently
    rewardActiveHatchling(
      xpGain = if (tier == RitualDefenseTier.SOVEREIGN_CONCENTRATE) 40 else 25,
      ritualDelta = 1
    )

    _lastRitualEvent.value = System.currentTimeMillis() to entry
    CrucibleAnvilAudio.playAnvilStrike(
      cardCount = when (tier) {
        RitualDefenseTier.SOVEREIGN_CONCENTRATE -> 12
        RitualDefenseTier.TEMPERED_AEGIS -> 7
        RitualDefenseTier.NACRE_VEIL -> 3
      },
      verdict = if (tier == RitualDefenseTier.SOVEREIGN_CONCENTRATE) {
        ForgeVerdict.CRYSTALLIZED
      } else {
        ForgeVerdict.TEMPERED
      }
    )
    return entry
  }

  fun selectActiveHatchling(id: Int) {
    val state = _mythEggs.value
    if (state.hatchlings.none { it.id == id }) return
    val updated = state.copy(activeHatchlingId = id)
    _mythEggs.value = updated
    persistMythEggs(updated)
    CrucibleAnvilAudio.playCardTap(6)
  }

  private fun rewardActiveHatchling(
    xpGain: Int,
    scarDelta: Int = 0,
    claimDelta: Int = 0,
    ritualDelta: Int = 0
  ) {
    val state = _mythEggs.value
    if (state.hatchlings.isEmpty()) return
    val targetId = state.activeHatchlingId ?: state.hatchlings.first().id
    val updatedList = state.hatchlings.map { companion ->
      if (companion.id == targetId) {
        companion.copy(
          xp = companion.xp + xpGain,
          scarsWitnessed = companion.scarsWitnessed + scarDelta,
          eggsClaimedTogether = companion.eggsClaimedTogether + claimDelta,
          ritualsBlessed = companion.ritualsBlessed + ritualDelta
        )
      } else {
        companion
      }
    }
    val updated = state.copy(hatchlings = updatedList)
    _mythEggs.value = updated
    persistMythEggs(updated)
  }

  /**
   * Claims today's single Myth Egg and tracks daily streak vs missed-day decay
   * relative to the persistent 10/31 began state. Active Ritual Room ward charges
   * absorb missed-day streak decay automatically.
   */
  fun claimDailyMythEgg(): Boolean {
    val today = todayDateKey()
    val state = _mythEggs.value
    if (state.lastClaimDateKey == today) return false

    val rawGapDays = if (state.lastClaimDateKey == null) 0
    else (daysBetweenDateKeys(state.lastClaimDateKey, today) - 1).coerceAtLeast(0)

    val ritualState = _oysterRitual.value
    val shieldedDays = if (rawGapDays > 0 && ritualState.activeWardCharges > 0) {
      minOf(rawGapDays, ritualState.activeWardCharges)
    } else {
      0
    }
    val remainingGapDays = rawGapDays - shieldedDays

    if (shieldedDays > 0) {
      val nextCharges = ritualState.activeWardCharges - shieldedDays
      val updatedRitual = ritualState.copy(
        activeWardCharges = nextCharges,
        activeDefenseTier = if (nextCharges == 0) null else ritualState.activeDefenseTier,
        decayShielded = ritualState.decayShielded + shieldedDays
      )
      _oysterRitual.value = updatedRitual
      persistOysterRitual(updatedRitual)
    }

    val newStreak = when {
      state.lastClaimDateKey == null -> 1
      remainingGapDays == 0 -> state.currentStreakDays + 1
      else -> 1
    }
    val updated = state.copy(
      availableEggs = state.availableEggs + 1,
      totalEggsClaimed = state.totalEggsClaimed + 1,
      lastClaimDateKey = today,
      currentStreakDays = newStreak,
      longestStreakDays = maxOf(state.longestStreakDays, newStreak),
      totalMissedDays = state.totalMissedDays + remainingGapDays
    )
    _mythEggs.value = updated
    persistMythEggs(updated)
    rewardActiveHatchling(xpGain = 10, claimDelta = 1)
    CrucibleAnvilAudio.playCardTap(newStreak.coerceAtMost(12))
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
    CrucibleAnvilAudio.playCardTap(5)
  }

  /**
   * Hatches one available Myth Egg yielding multiple rewards:
   * 1–3 cards (placed straight into Hand), a Relic, Thermal Essence, Vein Bonus,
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

    // Draw bonus cards scaled by tier (Solar Mythic = 3 total, Gilded/Ember = 2 total)
    val bonusCount = bonusCardCountForTier(projection.tier)
    val fallbackPool = CrucibleForgeCatalog.allCards.filter { it.id != awardedPrimary.id && it.id !in existingIds }
    val bonusCards = mutableListOf<ForgeCard>()
    for (b in 0 until bonusCount) {
      if (fallbackPool.isEmpty()) break
      val pick = fallbackPool[(seedIdx + (b + 1) * 53) % fallbackPool.size]
      if (bonusCards.none { it.id == pick.id }) bonusCards.add(pick)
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
      MythEggTier.SOLAR_MYTHIC -> "Unbroken heat yielded 3 cards, a mythic relic, and pure quench."
      MythEggTier.GILDED_FABLE -> "Steady attendance delivered 2 cards, a relic, and gold temper."
      MythEggTier.EMBER_RELIC -> "Moderate heat hatched 2 cards and a steady ember relic."
      MythEggTier.ASH_BOUND -> "Missed streak days cooled the hatch to 1 card and ash relic."
      MythEggTier.CRACKED_HOLLOW -> "Long streak loss cracked the shell into 1 card and a flare."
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
      extraShardLabels = bonusCards.map { "${it.code} ${it.form}" },
      relicName = relic,
      thermalEssenceLabel = essenceLabel,
      veinBonusMillions = veinBonus,
      oracleGuessTier = lockedGuess,
      oracleOutcome = oracleOutcome,
      oracleBonusPoints = oracleBonus
    )

    val newborn = hatchlingForEgg(
      eggNumber = hatched.eggNumber,
      tier = projection.tier,
      dateKey = today
    )
    val updatedEggs = state.copy(
      availableEggs = state.availableEggs - 1,
      hatchedEggs = listOf(hatched) + state.hatchedEggs,
      exactGuesses = state.exactGuesses + if (isExact) 1 else 0,
      totalGuesses = state.totalGuesses + if (lockedGuess != null) 1 else 0,
      oraclePoints = state.oraclePoints + oracleBonus,
      hatchlings = listOf(newborn) + state.hatchlings,
      activeHatchlingId = newborn.id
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

    // Place all newly hatched cards at the front of the active hand for immediate forging.
    val newCards = (listOf(awardedPrimary) + bonusCards)
      .filter { candidate -> _dealtHand.value.none { it.id == candidate.id } }
    if (newCards.isNotEmpty()) {
      _dealtHand.value = newCards + _dealtHand.value
    }
    _vaultMode.value = 0
    _lastHatchEvent.value = System.currentTimeMillis() to hatched
    CrucibleAnvilAudio.playCardTap(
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
      CrucibleAnvilAudio.playCardTap(current.size - 1)
      true
    } else if (current.size < MAX_ANVIL_CARDS) {
      _anvilCards.value = current + card
      CrucibleAnvilAudio.playCardTap(current.size + 1)
      true
    } else {
      false
    }
  }

  fun clearAnvil() {
    _anvilCards.value = emptyList()
  }

  fun breakSelectedCards(): Boolean {
    val selectedCards = _anvilCards.value
    if (selectedCards.isEmpty()) return false
    val handIds = _dealtHand.value.mapTo(mutableSetOf()) { it.id }
    if (selectedCards.any { it.id !in handIds }) return false

    val state = _archive.value
    var nextFragmentId = state.nextFragmentId
    val selectedIds = selectedCards.mapTo(mutableSetOf()) { it.id }
    val newFragments = selectedCards.flatMap { card ->
      listOf(
        CardFragment(nextFragmentId++, CardFragmentPart.DOMAIN, card),
        CardFragment(nextFragmentId++, CardFragmentPart.FORM, card)
      )
    }
    val updated = state.copy(
      cardFragments = newFragments + state.cardFragments,
      residualCards = state.residualCards.filterNot { it.id in selectedIds },
      nextFragmentId = nextFragmentId
    )
    _archive.value = updated
    persistArchive(updated)

    _dealtHand.value = _dealtHand.value.filterNot { it.id in selectedIds }
    _anvilCards.value = emptyList()
    CrucibleAnvilAudio.playCardTap(newFragments.size.coerceAtMost(12))
    return true
  }

  fun feedFragmentsToCauldron(fragmentIds: Set<Long>): Boolean {
    val state = _archive.value
    if (fragmentIds.isEmpty() || state.temperatureC >= MAX_FORGE_TEMP_C) return false
    if (state.cardFragments.count { it.fragmentId in fragmentIds } != fragmentIds.size) return false
    val heatGain = calculateCauldronHeatGain(
      fragmentIds.size,
      state.cauldronHeatRemainderHalfC
    )
    val temperatureC = (state.temperatureC + heatGain.wholeDegreesC)
      .coerceAtMost(MAX_FORGE_TEMP_C)
    val updated = state.copy(
      temperatureC = temperatureC,
      cauldronHeatRemainderHalfC = if (temperatureC == MAX_FORGE_TEMP_C) {
        0
      } else {
        heatGain.remainderHalfC
      },
      cardFragments = state.cardFragments.filterNot { it.fragmentId in fragmentIds }
    )
    _archive.value = updated
    persistArchive(updated)
    CrucibleAnvilAudio.playCardTap(fragmentIds.size.coerceAtMost(12))
    return true
  }

  fun forgeResidualCard(domainFragmentId: Long, formFragmentId: Long): ForgeCard? {
    val state = _archive.value
    val domainFragment = state.cardFragments.firstOrNull {
      it.fragmentId == domainFragmentId && it.part == CardFragmentPart.DOMAIN
    } ?: return null
    val formFragment = state.cardFragments.firstOrNull {
      it.fragmentId == formFragmentId && it.part == CardFragmentPart.FORM
    } ?: return null
    if (domainFragment.sourceCard.id == formFragment.sourceCard.id) return null

    val residual = buildResidualCard(domainFragment, formFragment, state.nextResidualNumber)
    val consumedIds = setOf(domainFragmentId, formFragmentId)
    val updated = state.copy(
      cardFragments = state.cardFragments.filterNot { it.fragmentId in consumedIds },
      residualCards = state.residualCards + residual,
      nextResidualNumber = state.nextResidualNumber + 1
    )
    _archive.value = updated
    persistArchive(updated)
    _dealtHand.value = listOf(residual) + _dealtHand.value
    _vaultMode.value = 0
    CrucibleAnvilAudio.playCardTap(2)
    return residual
  }

  fun clearLastStrikeEvent() {
    _lastStrikeEvent.value = null
  }

  /**
   * Irreversibly burns the active card combination onto the Crucible Ledger.
   * Updates forge temperature, clamped 0%-10% rate, and glowing domain veins permanently.
   */
  fun strikeAnvil(): ForgeScar? {
    val cards = _anvilCards.value
    if (cards.size < MIN_ANVIL_CARDS) return null
    val selectedIds = cards.mapTo(mutableSetOf()) { it.id }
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

    val ritualState = _oysterRitual.value
    val wardBlockedFracture = preview.projectedVerdict == ForgeVerdict.FRACTURED &&
      ritualState.activeWardCharges > 0
    val effectiveVerdict = if (wardBlockedFracture) ForgeVerdict.TEMPERED else preview.projectedVerdict
    val wardNote = if (wardBlockedFracture) {
      val activeLabel = ritualState.activeDefenseTier?.label ?: "Oyster Ward"
      val nextCharges = ritualState.activeWardCharges - 1
      val updatedRitual = ritualState.copy(
        activeWardCharges = nextCharges,
        activeDefenseTier = if (nextCharges == 0) null else ritualState.activeDefenseTier,
        fracturesBlocked = ritualState.fracturesBlocked + 1
      )
      _oysterRitual.value = updatedRitual
      persistOysterRitual(updatedRitual)
      " [Ward: $activeLabel blocked Fracture]"
    } else {
      ""
    }

    val scar = ForgeScar(
      scarNumber = scarNumber,
      scarCode = scarCode,
      alloyName = preview.projectedName,
      tier = preview.tier,
      verdict = effectiveVerdict,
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
      inscription = CrucibleForgeCatalog.buildInscription(preview, cards) + wardNote,
      forgedAtMs = System.currentTimeMillis()
    )

    val newArchive = ForgeArchiveState(
      temperatureC = preview.projectedHeatAfterC,
      cauldronHeatRemainderHalfC = state.cauldronHeatRemainderHalfC,
      currentRatePercent = preview.projectedRatePercent,
      totalFundVeinsMillions = ((state.totalFundVeinsMillions + preview.projectedFundDelta) * 10.0).roundToInt() / 10.0,
      domainVeinTotals = updatedDomainTotals,
      scars = listOf(scar) + state.scars,
      cardFragments = state.cardFragments,
      residualCards = state.residualCards.filterNot { it.id in selectedIds },
      nextFragmentId = state.nextFragmentId,
      nextResidualNumber = state.nextResidualNumber
    )

    _archive.value = newArchive
    persistArchive(newArchive)
    rewardActiveHatchling(xpGain = 15, scarDelta = 1)
    CrucibleAnvilAudio.playAnvilStrike(cards.size, effectiveVerdict)
    _anvilCards.value = emptyList()
    // Refresh hand so the next forging starts from fresh embers.
    _dealtHand.value = newArchive.residualCards + CrucibleForgeCatalog.drawHand(count = STARTER_HAND_SIZE)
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
    val cards = scar.cardTitles.joinToString("\n") { "- $it" }
    return buildString {
      append("${scar.scarCode} · ${scar.alloyName} [${scar.verdict.label}]\n")
      append("Tier: ${scar.tier.label} (${scar.cardIds.size} cards)\n")
      append("Temp: ${scar.tempBeforeC}°C → ${scar.tempAfterC}°C\n")
      append("Rate: ${fmt1(scar.rateBeforePercent)}% → ${fmt1(scar.rateAfterPercent)}% ($rSign${fmt1(scar.rateDeltaApplied)}%)\n")
      append("Allocation Vein: $fSign${fmt1(scar.fundDeltaMillions)}M\n")
      append("\n${scar.inscription}\n")
      append("\nForged Cards:\n$cards")
    }
  }

  private fun persistArchive(state: ForgeArchiveState) {
    val root = JSONObject().apply {
      put("temperatureC", state.temperatureC)
      put("cauldronHeatRemainderHalfC", state.cauldronHeatRemainderHalfC)
      put("currentRatePercent", state.currentRatePercent)
      put("totalFundVeinsMillions", state.totalFundVeinsMillions)
      put("nextFragmentId", state.nextFragmentId)
      put("nextResidualNumber", state.nextResidualNumber)
      val totalsObj = JSONObject()
      state.domainVeinTotals.forEach { (k, v) -> totalsObj.put(k, v) }
      put("domainVeinTotals", totalsObj)
      val fragmentsArr = JSONArray()
      state.cardFragments.forEach { fragment ->
        fragmentsArr.put(
          JSONObject().apply {
            put("fragmentId", fragment.fragmentId)
            put("part", fragment.part.name)
            put("sourceCard", forgeCardToJson(fragment.sourceCard))
          }
        )
      }
      put("cardFragments", fragmentsArr)
      put("residualCards", JSONArray().apply {
        state.residualCards.forEach { card -> put(forgeCardToJson(card)) }
      })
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
      val fragments = mutableListOf<CardFragment>()
      val fragmentsArr = root.optJSONArray("cardFragments") ?: JSONArray()
      for (i in 0 until fragmentsArr.length()) {
        val fragmentObj = fragmentsArr.optJSONObject(i) ?: continue
        val sourceCardObj = fragmentObj.optJSONObject("sourceCard") ?: continue
        val part = CardFragmentPart.entries.firstOrNull {
          it.name == fragmentObj.optString("part")
        } ?: continue
        fragments.add(
          CardFragment(
            fragmentId = fragmentObj.optLong("fragmentId", i.toLong() + 1L),
            part = part,
            sourceCard = forgeCardFromJson(sourceCardObj)
          )
        )
      }
      val residualCards = mutableListOf<ForgeCard>()
      val residualCardsArr = root.optJSONArray("residualCards") ?: JSONArray()
      for (i in 0 until residualCardsArr.length()) {
        residualCardsArr.optJSONObject(i)?.let { residualCards.add(forgeCardFromJson(it)) }
      }
      ForgeArchiveState(
        temperatureC = root.optInt("temperatureC", BASE_FORGE_TEMP_C),
        cauldronHeatRemainderHalfC = root.optInt("cauldronHeatRemainderHalfC", 0).coerceIn(0, 1),
        currentRatePercent = root.optDouble("currentRatePercent", BASE_FORGE_RATE_PERCENT),
        totalFundVeinsMillions = root.optDouble("totalFundVeinsMillions", 0.0),
        domainVeinTotals = totals,
        scars = scars,
        cardFragments = fragments,
        residualCards = residualCards,
        nextFragmentId = root.optLong(
          "nextFragmentId",
          (fragments.maxOfOrNull { it.fragmentId } ?: 0L) + 1L
        ),
        nextResidualNumber = root.optInt("nextResidualNumber", 1)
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
      if (state.activeHatchlingId != null) put("activeHatchlingId", state.activeHatchlingId)
      val hatchlingsArr = JSONArray()
      state.hatchlings.forEach { c ->
        hatchlingsArr.put(
          JSONObject().apply {
            put("id", c.id)
            put("name", c.name)
            put("species", c.species)
            put("tier", c.tier.name)
            put("hatchedDateKey", c.hatchedDateKey)
            put("xp", c.xp)
            put("scarsWitnessed", c.scarsWitnessed)
            put("eggsClaimedTogether", c.eggsClaimedTogether)
            put("ritualsBlessed", c.ritualsBlessed)
          }
        )
      }
      put("hatchlings", hatchlingsArr)
    }
    prefs.edit().putString(KEY_MYTH_EGGS_JSON, root.toString()).apply()
  }

  private fun forgeCardToJson(card: ForgeCard): JSONObject = JSONObject().apply {
    put("id", card.id)
    put("code", card.code)
    put("title", card.title)
    put("domain", card.domain.name)
    put("form", card.form)
    put("stance", card.stance)
    put("rateShift", card.rateShift)
    put("fundDeltaMillions", card.fundDeltaMillions)
    put("heatDeltaC", card.heatDeltaC)
    put("epigram", card.epigram)
  }

  private fun forgeCardFromJson(obj: JSONObject): ForgeCard = ForgeCard(
    id = obj.optInt("id", 1),
    code = obj.optString("code", "#0001"),
    title = obj.optString("title", "Recovered Card"),
    domain = domainOrFallback(obj.optString("domain")),
    form = obj.optString("form", "Residual"),
    stance = obj.optString("stance", "Recovered"),
    rateShift = obj.optDouble("rateShift", 0.0),
    fundDeltaMillions = obj.optDouble("fundDeltaMillions", 0.0),
    heatDeltaC = obj.optInt("heatDeltaC", 0),
    epigram = obj.optString("epigram", "")
  )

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
            shardAwardedTitle = o.optString("shardAwardedTitle", "Myth Card"),
            hatchedDateKey = o.optString("hatchedDateKey", todayDateKey()),
            note = cardTerminology(o.optString("note", "")),
            extraShardLabels = extras,
            relicName = cardTerminology(o.optString("relicName", "Ember Token")),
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

      val hatchlings = mutableListOf<HatchlingCompanion>()
      val hatchlingsArr = root.optJSONArray("hatchlings") ?: JSONArray()
      for (i in 0 until hatchlingsArr.length()) {
        val o = hatchlingsArr.optJSONObject(i) ?: continue
        val tier = mythEggTierOrFallback(o.optString("tier"))
        hatchlings.add(
          HatchlingCompanion(
            id = o.optInt("id", i + 1),
            name = o.optString("name", "Pip"),
            species = o.optString("species", "Verdant Shell Dino"),
            tier = tier,
            hatchedDateKey = o.optString("hatchedDateKey", todayDateKey()),
            xp = o.optInt("xp", 0).coerceAtLeast(0),
            scarsWitnessed = o.optInt("scarsWitnessed", 0).coerceAtLeast(0),
            eggsClaimedTogether = o.optInt("eggsClaimedTogether", 0).coerceAtLeast(0),
            ritualsBlessed = o.optInt("ritualsBlessed", 0).coerceAtLeast(0)
          )
        )
      }
      // Backfill companions for previously hatched eggs saved before hatchlings existed
      val hydratedHatchlings = if (hatchlings.isEmpty() && hatched.isNotEmpty()) {
        hatched.map { h -> hatchlingForEgg(h.eggNumber, h.tier, h.hatchedDateKey) }
      } else {
        hatchlings
      }
      val activeHatchlingId = if (root.has("activeHatchlingId") && !root.isNull("activeHatchlingId")) {
        root.optInt("activeHatchlingId")
      } else {
        hydratedHatchlings.firstOrNull()?.id
      }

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
        oraclePoints = root.optInt("oraclePoints", 0),
        hatchlings = hydratedHatchlings,
        activeHatchlingId = activeHatchlingId
      )
    } catch (_: Exception) {
      MythEggState(
        beganDateKey = DEFAULT_BEGAN_DATE_KEY,
        availableEggs = STARTER_EGG_COUNT
      )
    }
  }

  private fun persistOysterRitual(state: OysterRitualState) {
    val root = JSONObject().apply {
      put("savedOysters", state.savedOysters.coerceIn(0, MAX_SAVED_OYSTERS))
      put("savedMonthKeys", JSONArray(state.savedMonthKeys))
      if (state.lastClaimMonthKey != null) put("lastClaimMonthKey", state.lastClaimMonthKey)
      if (state.activeDefenseTier != null) put("activeDefenseTier", state.activeDefenseTier.name)
      put("activeWardCharges", state.activeWardCharges.coerceAtLeast(0))
      put("fracturesBlocked", state.fracturesBlocked.coerceAtLeast(0))
      put("decayShielded", state.decayShielded.coerceAtLeast(0))
      val logArr = JSONArray()
      state.ritualLog.forEach { entry ->
        logArr.put(
          JSONObject().apply {
            put("entryNumber", entry.entryNumber)
            put("tier", entry.tier.name)
            put("oystersSpent", entry.oystersSpent)
            put("dateKey", entry.dateKey)
            put("note", entry.note)
          }
        )
      }
      put("ritualLog", logArr)
    }
    prefs.edit().putString(KEY_OYSTER_RITUAL_JSON, root.toString()).apply()
  }

  private fun loadOysterRitual(): OysterRitualState {
    val raw = prefs.getString(KEY_OYSTER_RITUAL_JSON, null) ?: return OysterRitualState()
    return try {
      val root = JSONObject(raw)
      val monthArr = root.optJSONArray("savedMonthKeys") ?: JSONArray()
      val months = (0 until monthArr.length()).map { monthArr.getString(it) }
      val logArr = root.optJSONArray("ritualLog") ?: JSONArray()
      val log = mutableListOf<RitualLogEntry>()
      for (i in 0 until logArr.length()) {
        val o = logArr.optJSONObject(i) ?: continue
        log.add(
          RitualLogEntry(
            entryNumber = o.optInt("entryNumber", i + 1),
            tier = ritualTierOrFallback(o.optString("tier")),
            oystersSpent = o.optInt("oystersSpent", 1),
            dateKey = o.optString("dateKey", todayDateKey()),
            note = o.optString("note", "")
          )
        )
      }
      val lastMonth = if (root.has("lastClaimMonthKey") && !root.isNull("lastClaimMonthKey")) {
        root.optString("lastClaimMonthKey").takeIf { it.isNotBlank() }
      } else null
      val activeTier = if (root.has("activeDefenseTier") && !root.isNull("activeDefenseTier")) {
        ritualTierOrFallback(root.optString("activeDefenseTier"))
      } else null
      val charges = root.optInt("activeWardCharges", 0).coerceAtLeast(0)
      OysterRitualState(
        savedOysters = root.optInt("savedOysters", 0).coerceIn(0, MAX_SAVED_OYSTERS),
        savedMonthKeys = months,
        lastClaimMonthKey = lastMonth,
        activeDefenseTier = if (charges > 0) activeTier else null,
        activeWardCharges = charges,
        fracturesBlocked = root.optInt("fracturesBlocked", 0).coerceAtLeast(0),
        decayShielded = root.optInt("decayShielded", 0).coerceAtLeast(0),
        ritualLog = log
      )
    } catch (_: Exception) {
      OysterRitualState()
    }
  }

  private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)
}
