package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class Warrant(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val affectName: String = "",
  val empiricalAnchor: String = "",
  val philosophicalWarrant: String = "",
  val counterIllusion: String? = null,
  val isActive: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class GameRun(
  @DocumentId val id: String = "",
  val userId: String = "",
  val taxRatePercent: Double = 10.0,
  val finalTreasury: Double = 0.0,
  val civicTrust: Double = 0.0,
  val infrastructureHealth: Double = 0.0,
  val outcome: String = "",
  val ticksSurvived: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ConventionDispatch(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorName: String = "",
  val sector: String = "Governance",
  val title: String = "",
  val body: String = "",
  val warrantRef: String? = null,
  val parentDispatchId: String? = null,
  val visibility: String = "convention",
  @ServerTimestamp val createdAt: Timestamp? = null
)
