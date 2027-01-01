package com.example.data.crucible

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SurplusGreen
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToInt

enum class ForgeDomain(
  val label: String,
  val veinColor: Color,
  val descriptor: String
) {
  FISCAL("Fiscal", AmberGold, "Revenue & balance"),
  TRANSIT("Transit", EmpiricalCyan, "Rail, port & passage"),
  ECOLOGY("Ecology", SurplusGreen, "Water, soil & canopy"),
  CIVIC("Civic", AetherViolet, "Trust, juries & voice"),
  HOUSING("Housing", Color(0xFFE08D5B), "Shelter & density"),
  ENERGY("Energy", WarningAmber, "Grid, storage & sun"),
  HEALTH("Health", Color(0xFF67D8B6), "Care & resilience"),
  LABOR("Labor", Color(0xFFD9A36B), "Wages & craft"),
  CULTURE("Culture", Color(0xFFC29BFA), "Arts, commons & memory"),
  STEWARDSHIP("Stewardship", Color(0xFF7CB7E8), "Audits & long horizon")
}

enum class ForgeVerdict(val label: String, val color: Color) {
  CRYSTALLIZED("CRYSTALLIZED", EmpiricalCyan),
  TEMPERED("TEMPERED", SurplusGreen),
  SINGED("SINGED", WarningAmber),
  FRACTURED("FRACTURED", DeficitRed)
}

enum class AlloyTier(val label: String, val flavor: String) {
  DUAL_STRIKE("Dual Strike", "Two cards touch and the metal sings."),
  TRIAD_ALLOY("Triad Alloy", "Three cards braid and a new alloy is born."),
  QUAD_TEMPER("Quad Temper", "Four edges lock under measured heat."),
  QUINTUPLE_BRAID("Quintuple Braid", "Five desires fuse into a single spine."),
  SEPTET_CRUCIBLE("Septet Crucible", "Seven currents answer each other in fire."),
  HIGH_LATTICE("High Lattice", "A dense covenant scarred across the anvil."),
  SOVEREIGN_INTERLOCK("Sovereign Interlock", "Twelve cards interlock — the Crucible remembers its shape.");

  companion object {
    fun forCount(count: Int): AlloyTier = when {
      count <= 2 -> DUAL_STRIKE
      count == 3 -> TRIAD_ALLOY
      count == 4 -> QUAD_TEMPER
      count in 5..6 -> QUINTUPLE_BRAID
      count == 7 -> SEPTET_CRUCIBLE
      count in 8..11 -> HIGH_LATTICE
      else -> SOVEREIGN_INTERLOCK
    }
  }
}

data class ForgeCard(
  val id: Int, // 1..1961
  val code: String, // "#0001"
  val title: String,
  val domain: ForgeDomain,
  val form: String,
  val stance: String,
  val rateShift: Double, // percentage point impulse before 0%..10% clamp
  val fundDeltaMillions: Double, // +/- treasury vein shift
  val heatDeltaC: Int, // temperature impulse when struck
  val epigram: String
)

enum class CardFragmentPart(val label: String) {
  DOMAIN("Domain"),
  FORM("Form")
}

data class CardFragment(
  val fragmentId: Long,
  val part: CardFragmentPart,
  val sourceCard: ForgeCard
)

data class ForgePreview(
  val cardCount: Int,
  val tier: AlloyTier,
  val projectedName: String,
  val projectedVerdict: ForgeVerdict,
  val rateDelta: Double,
  val projectedRatePercent: Double,
  val projectedFundDelta: Double,
  val projectedHeatAfterC: Int,
  val heatDeltaC: Int,
  val dominantDomain: ForgeDomain
)

/**
 * Irreversible scar burned permanently into the Crucible Ledger.
 * No deletion or rollback exists by design.
 */
data class ForgeScar(
  val scarNumber: Int,
  val scarCode: String, // "SCAR-0001"
  val alloyName: String,
  val tier: AlloyTier,
  val verdict: ForgeVerdict,
  val cardIds: List<Int>,
  val cardTitles: List<String>,
  val dominantDomain: ForgeDomain,
  val domainDeltas: Map<String, Double>,
  val rateBeforePercent: Double,
  val rateAfterPercent: Double,
  val rateDeltaApplied: Double,
  val fundDeltaMillions: Double,
  val tempBeforeC: Int,
  val tempAfterC: Int,
  val inscription: String,
  val forgedAtMs: Long
)

data class ForgeArchiveState(
  val temperatureC: Int = BASE_FORGE_TEMP_C,
  val cauldronHeatRemainderHalfC: Int = 0,
  val currentRatePercent: Double = BASE_FORGE_RATE_PERCENT,
  val totalFundVeinsMillions: Double = 0.0,
  val domainVeinTotals: Map<String, Double> = emptyMap(),
  val scars: List<ForgeScar> = emptyList(),
  val cardFragments: List<CardFragment> = emptyList(),
  val residualCards: List<ForgeCard> = emptyList(),
  val nextFragmentId: Long = 1L,
  val nextResidualNumber: Int = 1
)

data class CauldronHeatGain(
  val wholeDegreesC: Int,
  val remainderHalfC: Int
)

fun calculateCauldronHeatGain(shardCount: Int, remainderHalfC: Int): CauldronHeatGain {
  require(shardCount >= 0)
  require(remainderHalfC in 0..1)
  val totalHalfDegrees = shardCount * 15 + remainderHalfC
  return CauldronHeatGain(
    wholeDegreesC = totalHalfDegrees / 2,
    remainderHalfC = totalHalfDegrees % 2
  )
}

const val BASE_FORGE_TEMP_C = 860
const val MIN_FORGE_TEMP_C = 640
const val MAX_FORGE_TEMP_C = 1520
const val BASE_FORGE_RATE_PERCENT = 4.0
const val MIN_FORGE_RATE_PERCENT = 0.0
const val MAX_FORGE_RATE_PERCENT = 10.0 // Hard suggested raise cap rule (0%-10%, never above)
const val MIN_ANVIL_CARDS = 2
const val MAX_ANVIL_CARDS = 12
const val RED_FOX_CARD_ID = 1961
const val TOTAL_FORGE_CARDS = 1961

// Myth Egg daily progression defaults
const val DEFAULT_BEGAN_DATE_KEY = "2026-10-31"
const val STARTER_HAND_SIZE = 9
const val STARTER_EGG_COUNT = 3

fun buildResidualCard(
  domainFragment: CardFragment,
  formFragment: CardFragment,
  residualNumber: Int
): ForgeCard {
  require(domainFragment.part == CardFragmentPart.DOMAIN)
  require(formFragment.part == CardFragmentPart.FORM)
  require(domainFragment.sourceCard.id != formFragment.sourceCard.id)
  require(residualNumber > 0)

  val domainCard = domainFragment.sourceCard
  val formCard = formFragment.sourceCard
  fun blended(valueA: Double, valueB: Double): Double =
    (((valueA + valueB) / 2.0) * 0.8 * 10.0).roundToInt() / 10.0

  return ForgeCard(
    id = -residualNumber,
    code = String.format(java.util.Locale.US, "R-%04d", residualNumber),
    title = "Residual ${domainCard.domain.label} ${formCard.form}",
    domain = domainCard.domain,
    form = formCard.form,
    stance = "Residual",
    rateShift = blended(domainCard.rateShift, formCard.rateShift)
      .coerceIn(-1.2, 1.6),
    fundDeltaMillions = blended(domainCard.fundDeltaMillions, formCard.fundDeltaMillions),
    heatDeltaC = ((domainCard.heatDeltaC + formCard.heatDeltaC) / 2.0 * 0.8).roundToInt(),
    epigram = "A residual ${domainCard.domain.label.lowercase()} current carries traces of " +
      "${domainCard.title} and ${formCard.title}."
  )
}

enum class MythEggTier(val label: String, val baseValue: Int, val color: Color) {
  SOLAR_MYTHIC("Solar Mythic", 1000, EmpiricalCyan),
  GILDED_FABLE("Gilded Fable", 680, AmberGold),
  EMBER_RELIC("Ember Relic", 420, WarningAmber),
  ASH_BOUND("Ash-Bound", 210, MutedSlate),
  CRACKED_HOLLOW("Cracked Hollow", 90, DeficitRed)
}

data class HatchedMythEgg(
  val eggNumber: Int,
  val tier: MythEggTier,
  val integrityPercent: Int,
  val valueScore: Int,
  val streakAtHatch: Int,
  val missedDaysAtHatch: Int,
  val daysSinceBegan: Int,
  val shardAwardedId: Int,
  val shardAwardedCode: String,
  val shardAwardedTitle: String,
  val hatchedDateKey: String,
  val note: String,
  val extraShardLabels: List<String> = emptyList(),
  val relicName: String = "Ember Token",
  val thermalEssenceLabel: String = "+15°C Spark",
  val veinBonusMillions: Double = 0.0,
  val oracleGuessTier: MythEggTier? = null,
  val oracleOutcome: String? = null,
  val oracleBonusPoints: Int = 0
)

data class MythEggState(
  val beganDateKey: String = DEFAULT_BEGAN_DATE_KEY,
  val availableEggs: Int = STARTER_EGG_COUNT,
  val totalEggsClaimed: Int = 0,
  val lastClaimDateKey: String? = null,
  val currentStreakDays: Int = 0,
  val longestStreakDays: Int = 0,
  val totalMissedDays: Int = 0,
  val hatchedEggs: List<HatchedMythEgg> = emptyList(),
  val guessedDateKey: String? = null,
  val guessedTier: MythEggTier? = null,
  val exactGuesses: Int = 0,
  val totalGuesses: Int = 0,
  val oraclePoints: Int = 0,
  val hatchlings: List<HatchlingCompanion> = emptyList(),
  val activeHatchlingId: Int? = null
)

data class ProjectedMythEgg(
  val tier: MythEggTier,
  val integrityPercent: Int,
  val valueScore: Int,
  val effectiveMissedDays: Int,
  val daysSinceBegan: Int
)

fun todayDateKey(): String {
  val cal = java.util.Calendar.getInstance()
  val y = cal.get(java.util.Calendar.YEAR)
  val m = cal.get(java.util.Calendar.MONTH) + 1
  val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
  return String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m, d)
}

fun offsetDateKey(baseKey: String, offsetDays: Int): String {
  val parts = baseKey.split("-")
  if (parts.size != 3) return baseKey
  val y = parts[0].toIntOrNull() ?: return baseKey
  val m = (parts[1].toIntOrNull() ?: return baseKey) - 1
  val d = parts[2].toIntOrNull() ?: return baseKey
  val cal = java.util.Calendar.getInstance().apply {
    set(y, m, d, 12, 0, 0)
    add(java.util.Calendar.DAY_OF_MONTH, offsetDays)
  }
  return String.format(
    java.util.Locale.US,
    "%04d-%02d-%02d",
    cal.get(java.util.Calendar.YEAR),
    cal.get(java.util.Calendar.MONTH) + 1,
    cal.get(java.util.Calendar.DAY_OF_MONTH)
  )
}

private fun parseEpochDay(dateKey: String): Long {
  val parts = dateKey.split("-")
  if (parts.size != 3) return 0L
  val y = parts[0].toIntOrNull() ?: return 0L
  val m = (parts[1].toIntOrNull() ?: return 0L) - 1
  val d = parts[2].toIntOrNull() ?: return 0L
  val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
    set(y, m, d, 0, 0, 0)
    set(java.util.Calendar.MILLISECOND, 0)
  }
  return cal.timeInMillis / 86_400_000L
}

fun daysBetweenDateKeys(startKey: String, endKey: String): Int =
  (parseEpochDay(endKey) - parseEpochDay(startKey)).toInt().coerceAtLeast(0)

fun formatBeganShort(dateKey: String): String {
  val parts = dateKey.split("-")
  if (parts.size != 3) return dateKey
  val m = parts[1].toIntOrNull() ?: return dateKey
  val d = parts[2].toIntOrNull() ?: return dateKey
  return "$m/$d"
}

fun evaluateMythEggResult(
  state: MythEggState,
  todayKey: String,
  forgeTempC: Int
): ProjectedMythEgg {
  val daysSinceBegan = daysBetweenDateKeys(state.beganDateKey, todayKey)
  val liveGap = if (state.lastClaimDateKey == null) 0
  else (daysBetweenDateKeys(state.lastClaimDateKey, todayKey) - 1).coerceAtLeast(0)
  val effectiveMissed = state.totalMissedDays + liveGap

  val streakBonus = (state.currentStreakDays * 4).coerceAtMost(24)
  val lossPenalty = (effectiveMissed * 12).coerceAtMost(72)
  val dormantDrag = if (state.lastClaimDateKey == null && daysSinceBegan > 30) {
    ((daysSinceBegan - 30) / 10).coerceAtMost(8)
  } else 0
  val forgeHeatBonus = if (forgeTempC in 960..1260) 4 else 0

  val integrity = (78 + streakBonus - lossPenalty - dormantDrag + forgeHeatBonus)
    .coerceIn(10, 100)

  val tier = when {
    integrity >= 92 && effectiveMissed == 0 -> MythEggTier.SOLAR_MYTHIC
    integrity >= 76 -> MythEggTier.GILDED_FABLE
    integrity >= 56 -> MythEggTier.EMBER_RELIC
    integrity >= 34 -> MythEggTier.ASH_BOUND
    else -> MythEggTier.CRACKED_HOLLOW
  }

  val valueScore = ((tier.baseValue * (integrity / 100.0)) + state.currentStreakDays * 18)
    .toInt()
    .coerceAtLeast(25)

  return ProjectedMythEgg(
    tier = tier,
    integrityPercent = integrity,
    valueScore = valueScore,
    effectiveMissedDays = effectiveMissed,
    daysSinceBegan = daysSinceBegan
  )
}

/**
 * Projects how a specific future day offset looks if claimed daily (streak grows)
 * vs. skipped (farther streak losses decay tier value).
 */
fun evaluateProjectedOffsetDay(
  state: MythEggState,
  baseTodayKey: String,
  offsetDays: Int,
  assumeStreakContinues: Boolean,
  forgeTempC: Int
): ProjectedMythEgg {
  val targetKey = offsetDateKey(baseTodayKey, offsetDays)
  if (offsetDays <= 0) return evaluateMythEggResult(state, baseTodayKey, forgeTempC)
  val simulated = if (assumeStreakContinues) {
    state.copy(
      currentStreakDays = state.currentStreakDays + offsetDays,
      lastClaimDateKey = offsetDateKey(targetKey, -1)
    )
  } else {
    state.copy(
      totalMissedDays = state.totalMissedDays + offsetDays,
      currentStreakDays = 0,
      lastClaimDateKey = baseTodayKey
    )
  }
  return evaluateMythEggResult(simulated, targetKey, forgeTempC)
}

fun pickMythRelic(tier: MythEggTier, eggNumber: Int): String {
  val options = when (tier) {
    MythEggTier.SOLAR_MYTHIC -> listOf("Sun-Vein Signet", "Crown of 10/31", "Zenith Crucible Core")
    MythEggTier.GILDED_FABLE -> listOf("Amber Compass", "Gilded Tongs", "Civic Mirror Seal")
    MythEggTier.EMBER_RELIC -> listOf("Cinder Chisel", "Warm Ash Vial", "Kiln Tally Key")
    MythEggTier.ASH_BOUND -> listOf("Dull Iron Nail", "Soot Ribbon", "Weathered Ledger Pin")
    MythEggTier.CRACKED_HOLLOW -> listOf("Split Shell Card", "Cold Flake", "Cracked Lens")
  }
  return options[eggNumber % options.size]
}

fun pickThermalEssence(tier: MythEggTier): Pair<String, Int> = when (tier) {
  MythEggTier.SOLAR_MYTHIC -> "Pure Quench (-25°C / +Vein)" to -25
  MythEggTier.GILDED_FABLE -> "Gold Temper (-10°C)" to -10
  MythEggTier.EMBER_RELIC -> "Steady Glow (+18°C)" to 18
  MythEggTier.ASH_BOUND -> "Smoke Surge (+30°C)" to 30
  MythEggTier.CRACKED_HOLLOW -> "Wild Flare (+45°C)" to 45
}

fun bonusCardCountForTier(tier: MythEggTier): Int = when (tier) {
  MythEggTier.SOLAR_MYTHIC -> 2 // 3 total cards
  MythEggTier.GILDED_FABLE -> 1 // 2 total cards
  MythEggTier.EMBER_RELIC -> 1 // 2 total cards
  MythEggTier.ASH_BOUND -> 0 // 1 total card
  MythEggTier.CRACKED_HOLLOW -> 0 // 1 total card
}

fun veinBonusForTier(tier: MythEggTier): Double = when (tier) {
  MythEggTier.SOLAR_MYTHIC -> 18.0
  MythEggTier.GILDED_FABLE -> 10.5
  MythEggTier.EMBER_RELIC -> 5.0
  MythEggTier.ASH_BOUND -> 2.0
  MythEggTier.CRACKED_HOLLOW -> 0.5
}

fun mythEggTierOrFallback(name: String): MythEggTier =
  MythEggTier.entries.firstOrNull { it.name == name } ?: MythEggTier.EMBER_RELIC

fun verdictColorOrFallback(name: String): ForgeVerdict =
  ForgeVerdict.entries.firstOrNull { it.name == name } ?: ForgeVerdict.TEMPERED

fun domainOrFallback(name: String): ForgeDomain =
  ForgeDomain.entries.firstOrNull { it.name == name } ?: ForgeDomain.FISCAL

fun tierOrFallback(name: String): AlloyTier =
  AlloyTier.entries.firstOrNull { it.name == name } ?: AlloyTier.DUAL_STRIKE

fun thermalColorForTemp(tempC: Int): Color = when {
  tempC < 880 -> Color(0xFF9E5A44)
  tempC < 1040 -> Color(0xFFD97736)
  tempC < 1200 -> AmberGold
  tempC < 1340 -> WarningAmber
  else -> EmpiricalCyan
}

fun thermalLabelForTemp(tempC: Int): String = when {
  tempC < 880 -> "DARK IRON"
  tempC < 1040 -> "CHERRY EMBER"
  tempC < 1200 -> "MOLTEN AMBER"
  tempC < 1340 -> "FORGE GOLD"
  else -> "WHITE CRUCIBLE"
}

// Oyster of Concentrate & Ritual Room (1st of month, bank up to 3x months for strongest defense)
const val MAX_SAVED_OYSTERS = 3
const val TEMPERED_SWEET_SPOT_C = 1120

enum class RitualDefenseTier(
  val label: String,
  val oystersCost: Int,
  val wardCharges: Int,
  val summary: String,
  val color: Color
) {
  NACRE_VEIL(
    label = "Nacre Veil",
    oystersCost = 1,
    wardCharges = 1,
    summary = "Blocks next Fracture or 1 missed-day egg decay; nudges heat toward 1120°C.",
    color = EmpiricalCyan
  ),
  TEMPERED_AEGIS(
    label = "Tempered Aegis",
    oystersCost = 2,
    wardCharges = 3,
    summary = "Blocks 3 Fractures or missed days; cools heat halfway toward 1120°C.",
    color = AmberGold
  ),
  SOVEREIGN_CONCENTRATE(
    label = "Sovereign Concentrate",
    oystersCost = 3,
    wardCharges = 7,
    summary = "Strongest Def (3x months). 7 ward charges, snaps heat to 1120°C & shields streak.",
    color = SurplusGreen
  );

  companion object {
    fun forCost(oysters: Int): RitualDefenseTier = when {
      oysters >= 3 -> SOVEREIGN_CONCENTRATE
      oysters == 2 -> TEMPERED_AEGIS
      else -> NACRE_VEIL
    }
  }
}

data class RitualLogEntry(
  val entryNumber: Int,
  val tier: RitualDefenseTier,
  val oystersSpent: Int,
  val dateKey: String,
  val note: String
)

data class OysterRitualState(
  val savedOysters: Int = 0,
  val savedMonthKeys: List<String> = emptyList(),
  val lastClaimMonthKey: String? = null,
  val activeDefenseTier: RitualDefenseTier? = null,
  val activeWardCharges: Int = 0,
  val fracturesBlocked: Int = 0,
  val decayShielded: Int = 0,
  val ritualLog: List<RitualLogEntry> = emptyList()
)

fun currentMonthKey(cal: java.util.Calendar = java.util.Calendar.getInstance()): String {
  val y = cal.get(java.util.Calendar.YEAR)
  val m = cal.get(java.util.Calendar.MONTH) + 1
  return String.format(java.util.Locale.US, "%04d-%02d", y, m)
}

fun isFirstOfMonthToday(cal: java.util.Calendar = java.util.Calendar.getInstance()): Boolean =
  cal.get(java.util.Calendar.DAY_OF_MONTH) == 1

fun nextFirstOfMonthLabel(cal: java.util.Calendar = java.util.Calendar.getInstance()): String {
  val next = (cal.clone() as java.util.Calendar).apply {
    set(java.util.Calendar.DAY_OF_MONTH, 1)
    add(java.util.Calendar.MONTH, 1)
  }
  val monthName = java.text.DateFormatSymbols(java.util.Locale.US)
    .shortMonths[next.get(java.util.Calendar.MONTH)]
  return "$monthName 1"
}

fun formatMonthShort(monthKey: String): String {
  val parts = monthKey.split("-")
  if (parts.size != 2) return monthKey
  val m = (parts[1].toIntOrNull() ?: return monthKey) - 1
  if (m !in 0..11) return monthKey
  val short = java.text.DateFormatSymbols(java.util.Locale.US).shortMonths[m]
  val yr = parts[0].takeLast(2)
  return "$short '$yr"
}

fun ritualTierOrFallback(name: String): RitualDefenseTier =
  RitualDefenseTier.entries.firstOrNull { it.name == name } ?: RitualDefenseTier.NACRE_VEIL

// Original spotted-egg hatchling companions whose progress saves permanently inside Crucible Ledger
enum class HatchlingStage(val label: String, val minXp: Int) {
  BABY("Hatchling", 0),
  FLEDGLING("Fledgling", 30),
  WARDEN("Warden", 80),
  APEX("Apex", 150)
}

data class HatchlingCompanion(
  val id: Int,
  val name: String,
  val species: String,
  val tier: MythEggTier,
  val hatchedDateKey: String,
  val xp: Int = 0,
  val scarsWitnessed: Int = 0,
  val eggsClaimedTogether: Int = 0,
  val ritualsBlessed: Int = 0
) {
  val stage: HatchlingStage
    get() = hatchlingStageForXp(xp)
}

fun hatchlingStageForXp(xp: Int): HatchlingStage = when {
  xp >= HatchlingStage.APEX.minXp -> HatchlingStage.APEX
  xp >= HatchlingStage.WARDEN.minXp -> HatchlingStage.WARDEN
  xp >= HatchlingStage.FLEDGLING.minXp -> HatchlingStage.FLEDGLING
  else -> HatchlingStage.BABY
}

fun hatchlingXpFraction(xp: Int): Float = when (hatchlingStageForXp(xp)) {
  HatchlingStage.BABY -> (xp.toFloat() / HatchlingStage.FLEDGLING.minXp).coerceIn(0f, 1f)
  HatchlingStage.FLEDGLING -> ((xp - HatchlingStage.FLEDGLING.minXp).toFloat() /
    (HatchlingStage.WARDEN.minXp - HatchlingStage.FLEDGLING.minXp)).coerceIn(0f, 1f)
  HatchlingStage.WARDEN -> ((xp - HatchlingStage.WARDEN.minXp).toFloat() /
    (HatchlingStage.APEX.minXp - HatchlingStage.WARDEN.minXp)).coerceIn(0f, 1f)
  HatchlingStage.APEX -> 1f
}

fun hatchlingForEgg(eggNumber: Int, tier: MythEggTier, dateKey: String): HatchlingCompanion {
  val names = listOf(
    "Pip", "Bramble", "Saffron", "Moss", "Sol",
    "Kestrel", "Flint", "Clover", "Vesper", "Reed"
  )
  val species = when (tier) {
    MythEggTier.SOLAR_MYTHIC -> "Solar Crest Drake"
    MythEggTier.GILDED_FABLE -> "Gilded Spot Hopper"
    MythEggTier.EMBER_RELIC -> "Verdant Shell Dino"
    MythEggTier.ASH_BOUND -> "Cinder Saddle Pip"
    MythEggTier.CRACKED_HOLLOW -> "Ash Crumb Hatchling"
  }
  return HatchlingCompanion(
    id = eggNumber,
    name = names[(eggNumber - 1).mod(names.size)],
    species = species,
    tier = tier,
    hatchedDateKey = dateKey
  )
}

fun MythEggState.activeHatchling(): HatchlingCompanion? =
  hatchlings.firstOrNull { it.id == activeHatchlingId } ?: hatchlings.firstOrNull()

val NeutralAsh: Color = MutedSlate

