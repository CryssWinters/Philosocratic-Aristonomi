package com.example.data.crucible

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CrucibleForgeCatalogTest {
  @Test
  fun `new forms extend catalog without shifting established card ids`() {
    val cards = CrucibleForgeCatalog.allCards

    assertEquals(TOTAL_FORGE_CARDS, cards.size)
    assertEquals(TOTAL_FORGE_CARDS, cards.map { it.id }.toSet().size)
    assertEquals("Anchor Stewardship Sanctuary", CrucibleForgeCatalog.findById(1680)?.title)
    assertEquals("Mutual Aid", CrucibleForgeCatalog.findById(1681)?.form)
    assertEquals("Restoration", CrucibleForgeCatalog.findById(1960)?.form)
    assertEquals("Red Fox Courier", CrucibleForgeCatalog.findById(RED_FOX_CARD_ID)?.title)
    assertNotNull(CrucibleForgeCatalog.findById(TOTAL_FORGE_CARDS))
  }

  @Test
  fun `domain and form fragments create a residual card`() {
    val sourceCards = CrucibleForgeCatalog.allCards.take(2)
    val residual = buildResidualCard(
      domainFragment = CardFragment(1, CardFragmentPart.DOMAIN, sourceCards[0]),
      formFragment = CardFragment(2, CardFragmentPart.FORM, sourceCards[1]),
      residualNumber = 1
    )

    assertEquals(-1, residual.id)
    assertEquals("R-0001", residual.code)
    assertEquals(sourceCards[0].domain, residual.domain)
    assertEquals(sourceCards[1].form, residual.form)
    assertEquals("Residual", residual.stance)
    assertTrue(residual.epigram.contains(sourceCards[0].title))
    assertTrue(residual.epigram.contains(sourceCards[1].title))
  }

  @Test(expected = IllegalArgumentException::class)
  fun `fragments from the same original card cannot make a residual`() {
    val sourceCard = CrucibleForgeCatalog.allCards.first()
    buildResidualCard(
      domainFragment = CardFragment(1, CardFragmentPart.DOMAIN, sourceCard),
      formFragment = CardFragment(2, CardFragmentPart.FORM, sourceCard),
      residualNumber = 1
    )
  }
}
