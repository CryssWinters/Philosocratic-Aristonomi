package com.example.data.crucible

import org.junit.Assert.assertEquals
import org.junit.Test

class CrucibleForgeModelsTest {
  @Test
  fun `cauldron preserves half degree heat across separate shard feedings`() {
    val firstShard = calculateCauldronHeatGain(shardCount = 1, remainderHalfC = 0)
    val secondShard = calculateCauldronHeatGain(shardCount = 1, remainderHalfC = firstShard.remainderHalfC)

    assertEquals(7, firstShard.wholeDegreesC)
    assertEquals(1, firstShard.remainderHalfC)
    assertEquals(8, secondShard.wholeDegreesC)
    assertEquals(0, secondShard.remainderHalfC)
  }

  @Test
  fun `cauldron heats by fifteen degrees for every two shards`() {
    val heat = calculateCauldronHeatGain(shardCount = 4, remainderHalfC = 0)

    assertEquals(30, heat.wholeDegreesC)
    assertEquals(0, heat.remainderHalfC)
  }
}
