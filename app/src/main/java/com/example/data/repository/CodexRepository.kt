package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.ConventionDispatch
import com.example.data.model.GameRun
import com.example.data.model.Warrant
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "CodexRepository"

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

fun handleFirestoreError(
  exception: Throwable,
  operationType: OperationType,
  path: String?
): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
    ?: causes.firstOrNull { it !is CancellationException }
    ?: exception

  val currentUser = try {
    FirebaseAuth.getInstance().currentUser
  } catch (_: Exception) {
    null
  }

  val providerInfoList = currentUser?.providerData?.map { provider ->
    JSONObject().apply {
      put("providerId", provider.providerId)
      put("email", provider.email)
    }
  } ?: emptyList()

  val authInfoJson = JSONObject().apply {
    put("userId", currentUser?.uid)
    put("email", currentUser?.email)
    put("emailVerified", currentUser?.isEmailVerified)
    put("tenantId", currentUser?.tenantId)
    put("providerInfo", JSONArray(providerInfoList))
  }

  val errorInfoJson = JSONObject().apply {
    put("error", rootError.message ?: rootError.toString())
    put("operationType", operationType.value)
    put("path", path)
    put("authInfo", authInfoJson)
  }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

class CodexRepository(private val db: FirebaseFirestore) {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val auth = Firebase.auth

  fun isSignedIn(): Boolean = !auth.currentUser?.uid.isNullOrBlank()

  fun observeAuthUid(): Flow<String?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      trySend(firebaseAuth.currentUser?.uid)
    }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
  }.distinctUntilChanged()

  fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun currentDelegateDisplayName(): String {
    val name = auth.currentUser?.displayName?.trim()
    return if (!name.isNullOrBlank()) name.take(80) else "Space Delegate"
  }

  fun observeWarrants(): Flow<List<Warrant>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/warrants"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("warrants")
        .snapshots()
        .map { snapshot -> snapshot.toObjects(Warrant::class.java) }
        .catch { error ->
          handleFirestoreError(error, OperationType.LIST, path)
          throw error
        }
    )
  }

  suspend fun createWarrant(
    title: String,
    affectName: String,
    empiricalAnchor: String,
    philosophicalWarrant: String,
    counterIllusion: String? = null,
    isActive: Boolean = true
  ): String {
    val uid = requireUserId()
    val path = "users/$uid/warrants"
    return try {
      val collectionRef = db.collection("users").document(uid).collection("warrants")
      val payload = mutableMapOf<String, Any>(
        "userId" to uid,
        "title" to title.trim().take(200),
        "affectName" to affectName.trim().take(100),
        "empiricalAnchor" to empiricalAnchor.trim().take(2000),
        "philosophicalWarrant" to philosophicalWarrant.trim().take(3000),
        "isActive" to isActive,
        "createdAt" to FieldValue.serverTimestamp()
      )
      if (!counterIllusion.isNullOrBlank()) {
        payload["counterIllusion"] = counterIllusion.trim().take(1000)
      }

      val docRef = collectionRef.add(payload).await()
      docRef.id
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      throw e
    }
  }

  suspend fun toggleWarrantActive(warrantId: String, currentActive: Boolean) {
    val uid = requireUserId()
    val path = "users/$uid/warrants/$warrantId"
    try {
      db.collection("users").document(uid).collection("warrants").document(warrantId)
        .update(
          mapOf(
            "isActive" to !currentActive,
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      throw e
    }
  }

  suspend fun deleteWarrant(warrantId: String) {
    val uid = requireUserId()
    val path = "users/$uid/warrants/$warrantId"
    try {
      db.collection("users").document(uid).collection("warrants").document(warrantId).delete().await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      throw e
    }
  }

  suspend fun recordGameRun(run: GameRun): String {
    val uid = requireUserId()
    val path = "users/$uid/game_runs"
    return try {
      val collectionRef = db.collection("users").document(uid).collection("game_runs")
      val payload = mapOf(
        "userId" to uid,
        "taxRatePercent" to run.taxRatePercent,
        "finalTreasury" to run.finalTreasury,
        "civicTrust" to run.civicTrust,
        "infrastructureHealth" to run.infrastructureHealth,
        "outcome" to run.outcome.take(200),
        "ticksSurvived" to run.ticksSurvived,
        "createdAt" to FieldValue.serverTimestamp()
      )
      val docRef = collectionRef.add(payload).await()
      docRef.id
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      throw e
    }
  }

  fun observeGameRuns(): Flow<List<GameRun>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/game_runs"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("game_runs")
        .snapshots()
        .map { snapshot -> snapshot.toObjects(GameRun::class.java) }
        .catch { error ->
          handleFirestoreError(error, OperationType.LIST, path)
          throw error
        }
    )
  }

  fun observeDispatches(): Flow<List<ConventionDispatch>> = flow {
    requireUserId()
    val path = "convention_dispatches"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", "convention")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(ConventionDispatch::class.java)
            .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          handleFirestoreError(error, OperationType.LIST, path)
          throw error
        }
    )
  }

  suspend fun postDispatch(
    sector: String,
    title: String,
    body: String,
    warrantRef: String? = null,
    parentDispatchId: String? = null
  ): String {
    val uid = requireUserId()
    val path = "convention_dispatches"
    val validSector = if (sector in CONVENTION_SECTORS) sector else CONVENTION_SECTORS.first()
    return try {
      val payload = mutableMapOf<String, Any>(
        "authorUid" to uid,
        "authorName" to currentDelegateDisplayName(),
        "sector" to validSector,
        "title" to title.trim().take(200),
        "body" to body.trim().take(4000),
        "visibility" to "convention",
        "createdAt" to FieldValue.serverTimestamp()
      )
      if (!warrantRef.isNullOrBlank()) {
        payload["warrantRef"] = warrantRef.trim().take(200)
      }
      if (!parentDispatchId.isNullOrBlank()) {
        payload["parentDispatchId"] = parentDispatchId.trim().take(128)
      }

      val docRef = db.collection(path).add(payload).await()
      docRef.id
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      throw e
    }
  }

  suspend fun deleteDispatch(dispatchId: String) {
    requireUserId()
    val path = "convention_dispatches/$dispatchId"
    try {
      db.collection("convention_dispatches").document(dispatchId).delete().await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      throw e
    }
  }

  companion object {
    val CONVENTION_SECTORS = listOf(
      "Governance",
      "10% Fiscal Pact",
      "Orbital Ecology",
      "Empirical Ethics"
    )
  }
}
