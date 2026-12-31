package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.GameRun
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CodexRepositoryRuleTest : FirestoreEmulatorTestBase() {

  @Test
  fun createWarrant_authenticatedOwner_succeeds() = runBlocking<Unit> {
    signInTestUser("alice@consortium.org")
    val repo = CodexRepository(firestore)

    val id = withTimeout(5000L) {
      repo.createWarrant(
        title = "The 10% Fiscal Pivot",
        affectName = "Solidarity",
        empiricalAnchor = "10% baseline tax funded infrastructure without depressing consumption velocity.",
        philosophicalWarrant = "What warrants the affect of security is shared baseline civic resilience.",
        counterIllusion = "Not an ideological mandate, but an empirically sustained public compact.",
        isActive = true
      )
    }

    assertTrue(id.isNotEmpty())
  }

  @Test
  fun observeWarrants_authenticatedOwner_returnsMatchingData() = runBlocking<Unit> {
    signInTestUser("bob@consortium.org")
    val repo = CodexRepository(firestore)

    val id = withTimeout(5000L) {
      repo.createWarrant(
        title = "Pragmatic Empirical Check",
        affectName = "Tension",
        empiricalAnchor = "Supply chain friction noted in Sector 3.",
        philosophicalWarrant = "Friction warrants vigilance rather than resignation.",
        isActive = true
      )
    }

    val list = withTimeout(5000L) {
      repo.observeWarrants().first { it.any { w -> w.id == id } }
    }

    assertTrue(list.map { it.id }.contains(id))
  }

  @Test
  fun recordGameRun_authenticatedOwner_succeeds() = runBlocking<Unit> {
    signInTestUser("carol@consortium.org")
    val repo = CodexRepository(firestore)

    val runId = withTimeout(5000L) {
      repo.recordGameRun(
        GameRun(
          taxRatePercent = 10.0,
          finalTreasury = 5200.0,
          civicTrust = 85.0,
          infrastructureHealth = 90.0,
          outcome = "Flourishing Equilibrium",
          ticksSurvived = 60
        )
      )
    }

    assertTrue(runId.isNotEmpty())
  }

  @Test
  fun observeWarrants_unauthenticatedUser_failsWithPermissionDenied() = runBlocking<Unit> {
    auth.signOut()
    val repo = CodexRepository(firestore)

    val exception = assertThrows(Exception::class.java) {
      runBlocking {
        withTimeout(3000L) {
          repo.observeWarrants().first()
        }
      }
    }

    val rootMessage = exception.message ?: ""
    val hasAuthRequirement = rootMessage.contains("User must be signed in") ||
      (exception.unwrapFirestoreException()?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
    assertTrue(hasAuthRequirement)
  }

  @Test
  fun postAndObserveDispatch_authenticatedDelegates_succeeds() = runBlocking<Unit> {
    signInTestUser("delegate1@consortium.org")
    val repo = CodexRepository(firestore)

    val dispatchId = withTimeout(5000L) {
      repo.postDispatch(
        sector = "10% Fiscal Pact",
        title = "Orbital Habitat 10% Charter",
        body = "Empirical modeling shows 10% public contribution sustains life-support grids across all sectors.",
        warrantRef = "The 10% Fiscal Pivot"
      )
    }
    assertTrue(dispatchId.isNotEmpty())

    // Another signed-in delegate can read convention dispatches
    signInTestUser("delegate2@consortium.org")
    val dispatches = withTimeout(5000L) {
      repo.observeDispatches().first { list -> list.any { it.id == dispatchId } }
    }
    assertTrue(dispatches.map { it.id }.contains(dispatchId))
  }

  @Test
  fun deleteDispatch_nonAuthorDelegate_failsWithPermissionDenied() = runBlocking<Unit> {
    signInTestUser("author@consortium.org")
    val repo = CodexRepository(firestore)

    val dispatchId = withTimeout(5000L) {
      repo.postDispatch(
        sector = "Governance",
        title = "Convention Quorum Accord",
        body = "All four Earth-sent sectors ratify open empirical deliberation."
      )
    }

    signInTestUser("other_delegate@consortium.org")
    val exception = assertThrows(Exception::class.java) {
      runBlocking {
        withTimeout(5000L) {
          repo.deleteDispatch(dispatchId)
        }
      }
    }
    assertEquals(
      FirebaseFirestoreException.Code.PERMISSION_DENIED,
      exception.unwrapFirestoreException()?.code
    )
  }

  @Test
  fun postDispatch_unauthenticatedUser_fails() = runBlocking<Unit> {
    auth.signOut()
    val repo = CodexRepository(firestore)

    val exception = assertThrows(Exception::class.java) {
      runBlocking {
        withTimeout(3000L) {
          repo.postDispatch(
            sector = "Governance",
            title = "Unauthorized Dispatch",
            body = "Should fail."
          )
        }
      }
    }
    val rootMessage = exception.message ?: ""
    val hasAuthRequirement = rootMessage.contains("User must be signed in") ||
      (exception.unwrapFirestoreException()?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
    assertTrue(hasAuthRequirement)
  }
}
