package com.example.data.crucible

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Deterministic generator for the 1,960-card civic catalog plus an original showcase card.
 * Zero network cost, zero memory waste, instant lookup and combinatorial forging.
 */
object CrucibleForgeCatalog {

  private val establishedForms = listOf(
    "Warrant", "Tax Cap", "Compact", "Commons", "Reserve", "Audit",
    "Dividend", "Bridge", "Charter", "Corridor", "Levy", "Sanctuary"
  )

  private val newForms = listOf("Mutual Aid", "Restoration")

  private val stances = listOf(
    "Tempered", "Open-Book", "Sunlit", "Ironclad", "Slow-Burn", "Measured", "Covenant",
    "Salt-Line", "Modular", "Civic", "Ash-Cut", "Reciprocal", "Threshold", "Anchor"
  )

  private val epigramStarts = listOf(
    "Binds promise to",
    "Trades swift speed for",
    "Tests local will against",
    "Shifts idle weight toward",
    "Weighs present tax on",
    "Carves durable space for",
    "Holds bright heat over"
  )

  private val epigramEnds = listOf(
    "measurable public upkeep.",
    "quiet neighborhood durability.",
    "open audit across cycles.",
    "shared risk below the 10% cap.",
    "long-horizon shelter and trust.",
    "reversible means, lasting scars.",
    "what residents actually feel."
  )

  val allCards: List<ForgeCard> by lazy {
    val result = ArrayList<ForgeCard>(TOTAL_FORGE_CARDS)
    var id = 1
    fun appendForms(domain: ForgeDomain, domainIndex: Int, forms: List<String>, formOffset: Int) {
      forms.forEachIndexed { formIndex, form ->
        val fIdx = formIndex + formOffset
        stances.forEachIndexed { sIdx, stance ->
          val seed = id * 31 + domainIndex * 97 + fIdx * 13 + sIdx * 7
          val rawRate = when {
            form == "Mutual Aid" -> -0.3 + ((seed % 9) * 0.07)
            form == "Restoration" -> -0.2 + ((seed % 8) * 0.06)
            fIdx == 1 || fIdx == 10 -> 0.2 + ((seed % 9) * 0.12) // Tax Cap / Levy nudge slightly up
            fIdx == 4 || fIdx == 5 -> -0.35 + ((seed % 7) * 0.08) // Reserve / Audit stabilize or trim
            fIdx == 6 -> -0.45 + ((seed % 6) * 0.1) // Dividend eases burden
            else -> ((seed % 11) - 5) * 0.14
          }
          val rateShift = ((rawRate * 10.0).roundToInt() / 10.0).coerceIn(-1.2, 1.6)

          val rawFund = when (domain) {
            ForgeDomain.FISCAL, ForgeDomain.STEWARDSHIP -> 4.0 + (seed % 14) * 1.4
            ForgeDomain.TRANSIT, ForgeDomain.HOUSING, ForgeDomain.ENERGY -> -6.5 + (seed % 18) * 1.1
            ForgeDomain.ECOLOGY, ForgeDomain.HEALTH -> -4.5 + (seed % 15) * 1.0
            else -> -3.5 + (seed % 14) * 0.9
          }
          val fundDelta = ((rawFund * 10.0).roundToInt() / 10.0)

          val heatDelta = when {
            form == "Restoration" -> -12 + (seed % 25)
            domain == ForgeDomain.STEWARDSHIP || form == "Audit" -> -18 + (seed % 26)
            domain == ForgeDomain.ECOLOGY || form == "Sanctuary" -> -12 + (seed % 32)
            form == "Tax Cap" || form == "Levy" -> 22 + (seed % 34)
            else -> 8 + (seed % 40)
          }

          val title = "$stance ${domain.label} $form"
          val epigram = when (form) {
            "Mutual Aid" ->
              "${domain.label} mutual aid sends help where people need it and records who benefits."
            "Restoration" ->
              "${domain.label} restoration repairs worn systems and tests whether improvements last."
            else ->
              "${epigramStarts[(domainIndex + fIdx + sIdx) % epigramStarts.size]} " +
                epigramEnds[(domainIndex * 3 + fIdx + sIdx * 2) % epigramEnds.size]
          }

          result.add(
            ForgeCard(
              id = id,
              code = String.format(Locale.US, "#%04d", id),
              title = title,
              domain = domain,
              form = form,
              stance = stance,
              rateShift = rateShift,
              fundDeltaMillions = fundDelta,
              heatDeltaC = heatDelta,
              epigram = epigram
            )
          )
          id++
        }
      }
    }

    // Keep established card IDs unchanged; new forms occupy IDs after the original catalog.
    ForgeDomain.entries.forEachIndexed { domainIndex, domain ->
      appendForms(domain, domainIndex, establishedForms, formOffset = 0)
    }
    ForgeDomain.entries.forEachIndexed { domainIndex, domain ->
      appendForms(domain, domainIndex, newForms, formOffset = establishedForms.size)
    }
    result.add(
      ForgeCard(
        id = RED_FOX_CARD_ID,
        code = String.format(Locale.US, "#%04d", RED_FOX_CARD_ID),
        title = "Red Fox Courier",
        domain = ForgeDomain.TRANSIT,
        form = "Motorcycle",
        stance = "Scarlet Runner",
        rateShift = -0.2,
        fundDeltaMillions = -2.4,
        heatDeltaC = 11,
        epigram = "Redline runs hot; the fox delivers the warning before the bridge goes dark."
      )
    )

    result
  }

  private val cardsById: Map<Int, ForgeCard> by lazy {
    allCards.associateBy { it.id }
  }

  fun findById(id: Int): ForgeCard? = cardsById[id]

  fun drawHand(count: Int = 12, excludeIds: Set<Int> = emptySet(), seed: Long = System.nanoTime()): List<ForgeCard> {
    val rng = Random(seed)
    val pool = if (excludeIds.isEmpty()) allCards else allCards.filterNot { it.id in excludeIds }
    if (pool.size <= count) return pool
    // Ensure domain diversity across the drawn hand so combinations sing immediately.
    val chosen = mutableListOf<ForgeCard>()
    val byDomain = pool.groupBy { it.domain }.values.shuffled(rng)
    byDomain.forEach { bucket ->
      if (chosen.size < count && bucket.isNotEmpty()) {
        chosen.add(bucket[rng.nextInt(bucket.size)])
      }
    }
    val chosenIds = chosen.mapTo(mutableSetOf()) { it.id }
    val remaining = pool.filterNot { it.id in chosenIds }.shuffled(rng)
    for (card in remaining) {
      if (chosen.size >= count) break
      chosen.add(card)
    }
    return chosen
  }

  fun previewCombination(
    selectedCards: List<ForgeCard>,
    currentTempC: Int,
    currentRatePercent: Double
  ): ForgePreview? {
    if (selectedCards.size < MIN_ANVIL_CARDS) return null
    val count = selectedCards.size
    val tier = AlloyTier.forCount(count)
    val domainCounts = selectedCards.groupingBy { it.domain }.eachCount()
    val dominantDomain = domainCounts.maxByOrNull { it.value }?.key ?: selectedCards.first().domain

    // Synergy bonus cools erratic heat when cards braid shared domains or include Audit/Stewardship.
    val maxShared = domainCounts.values.maxOrNull() ?: 1
    val hasStabilizer = selectedCards.any { it.form == "Audit" || it.domain == ForgeDomain.STEWARDSHIP }
    val synergyBonus = (maxShared - 1) * 0.12 + if (hasStabilizer) 0.15 else 0.0

    val rawRateDelta = selectedCards.sumOf { it.rateShift } / (1.0 + count * 0.18)
    val projectedRate = (currentRatePercent + rawRateDelta)
      .coerceIn(MIN_FORGE_RATE_PERCENT, MAX_FORGE_RATE_PERCENT)
    val appliedRateDelta = ((projectedRate - currentRatePercent) * 100.0).roundToInt() / 100.0

    val rawFund = selectedCards.sumOf { it.fundDeltaMillions } * (1.0 + synergyBonus * 0.35)
    val projectedFund = ((rawFund * 10.0).roundToInt() / 10.0)

    val heatImpulse = selectedCards.sumOf { it.heatDeltaC } / 2 + (count - 2) * 14
    val stabilizedHeat = if (hasStabilizer) (heatImpulse * 0.65).roundToInt() else heatImpulse
    val tempAfter = (currentTempC + stabilizedHeat).coerceIn(MIN_FORGE_TEMP_C, MAX_FORGE_TEMP_C)
    val actualHeatDelta = tempAfter - currentTempC

    val verdict = when {
      tempAfter >= 1400 || (abs(rawRateDelta) > 2.2 && !hasStabilizer) -> ForgeVerdict.FRACTURED
      count >= 5 && hasStabilizer && tempAfter in 960..1320 -> ForgeVerdict.CRYSTALLIZED
      tempAfter > 1300 || projectedFund < -16.0 -> ForgeVerdict.SINGED
      else -> ForgeVerdict.TEMPERED
    }

    val prefix = when {
      tempAfter >= 1340 -> "White-Heat"
      tempAfter >= 1180 -> "Amber-Vein"
      tempAfter >= 1000 -> "Ember-Bound"
      hasStabilizer -> "Ash-Tempered"
      else -> "Cold-Iron"
    }
    val noun = when (tier) {
      AlloyTier.DUAL_STRIKE -> "Chord"
      AlloyTier.TRIAD_ALLOY -> "Triad"
      AlloyTier.QUAD_TEMPER -> "Square"
      AlloyTier.QUINTUPLE_BRAID -> "Braid"
      AlloyTier.SEPTET_CRUCIBLE -> "Crucible"
      AlloyTier.HIGH_LATTICE -> "Lattice"
      AlloyTier.SOVEREIGN_INTERLOCK -> "Sovereign"
    }
    val projectedName = "$prefix ${dominantDomain.label} $noun"

    return ForgePreview(
      cardCount = count,
      tier = tier,
      projectedName = projectedName,
      projectedVerdict = verdict,
      rateDelta = appliedRateDelta,
      projectedRatePercent = ((projectedRate * 10.0).roundToInt() / 10.0),
      projectedFundDelta = projectedFund,
      projectedHeatAfterC = tempAfter,
      heatDeltaC = actualHeatDelta,
      dominantDomain = dominantDomain
    )
  }

  fun buildInscription(preview: ForgePreview, cards: List<ForgeCard>): String {
    val rateSign = if (preview.rateDelta >= 0) "+" else ""
    val fundSign = if (preview.projectedFundDelta >= 0) "+" else ""
    val sample = cards.take(2).joinToString(" & ") { it.form }
    return when (preview.projectedVerdict) {
      ForgeVerdict.CRYSTALLIZED ->
        "$sample crystallized cleanly into permanent veins (${rateSign}${fmt1(preview.rateDelta)}% rate, ${fundSign}${fmt1(preview.projectedFundDelta)}M)."
      ForgeVerdict.TEMPERED ->
        "$sample held true under ${preview.projectedHeatAfterC}°C (${rateSign}${fmt1(preview.rateDelta)}% rate, ${fundSign}${fmt1(preview.projectedFundDelta)}M)."
      ForgeVerdict.SINGED ->
        "High heat singed the rim around $sample; expect tighter margins on the next forging."
      ForgeVerdict.FRACTURED ->
        "The metal cracked along $sample under extreme heat. The scar stays burned in the Crucible."
    }
  }

  private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)
}
