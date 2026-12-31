package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

private const val FAUNDESK_PREFS = "affect_warrant_faundesk_log"
private const val KEY_ENTRIES = "faundesk_entries_json"
private const val KEY_LOGGING_MODE = "faundesk_logging_mode_enabled"

enum class FaundeskStatus(val label: String) {
  OPEN("Open"),
  IN_PROGRESS("In Progress"),
  WAITING("Waiting"),
  RESOLVED("Resolved");

  fun next(): FaundeskStatus {
    val list = entries
    return list[(ordinal + 1) % list.size]
  }

  companion object {
    fun fromRaw(raw: String): FaundeskStatus =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
        ?: OPEN
  }
}

enum class FaundeskPriority(val label: String) {
  LOW("Low"),
  NORMAL("Normal"),
  HIGH("High");

  companion object {
    fun fromRaw(raw: String): FaundeskPriority =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
        ?: NORMAL
  }
}

data class FaundeskLogEntry(
  val id: String,
  val ticketRef: String,
  val title: String,
  val notes: String,
  val status: FaundeskStatus,
  val priority: FaundeskPriority,
  val createdAtMs: Long,
  val updatedAtMs: Long
)

class FaundeskLogViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs = application.getSharedPreferences(FAUNDESK_PREFS, Context.MODE_PRIVATE)

  private val _loggingModeEnabled = MutableStateFlow(prefs.getBoolean(KEY_LOGGING_MODE, true))
  val loggingModeEnabled: StateFlow<Boolean> = _loggingModeEnabled.asStateFlow()

  private val _entries = MutableStateFlow(loadEntries())
  val entries: StateFlow<List<FaundeskLogEntry>> = _entries.asStateFlow()

  private val _statusFilter = MutableStateFlow<FaundeskStatus?>(null)
  val statusFilter: StateFlow<FaundeskStatus?> = _statusFilter.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  fun setLoggingModeEnabled(enabled: Boolean) {
    _loggingModeEnabled.value = enabled
    prefs.edit().putBoolean(KEY_LOGGING_MODE, enabled).apply()
  }

  fun setStatusFilter(status: FaundeskStatus?) {
    _statusFilter.value = if (_statusFilter.value == status) null else status
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun addEntry(
    ticketRef: String,
    title: String,
    notes: String,
    status: FaundeskStatus,
    priority: FaundeskPriority
  ): Boolean {
    val cleanTitle = title.trim()
    if (cleanTitle.isBlank()) return false
    val now = System.currentTimeMillis()
    val ref = ticketRef.trim().ifBlank { "FD-${100 + _entries.value.size + 1}" }
    val item = FaundeskLogEntry(
      id = "fd_$now",
      ticketRef = ref,
      title = cleanTitle,
      notes = notes.trim(),
      status = status,
      priority = priority,
      createdAtMs = now,
      updatedAtMs = now
    )
    val updated = listOf(item) + _entries.value
    _entries.value = updated
    saveEntries(updated)
    return true
  }

  fun cycleStatus(id: String) {
    val now = System.currentTimeMillis()
    val updated = _entries.value.map { e ->
      if (e.id == id) e.copy(status = e.status.next(), updatedAtMs = now) else e
    }
    _entries.value = updated
    saveEntries(updated)
  }

  fun deleteEntry(id: String) {
    val updated = _entries.value.filterNot { it.id == id }
    _entries.value = updated
    saveEntries(updated)
  }

  fun buildExportSummary(): String {
    if (_entries.value.isEmpty()) return "Crucible Ledger · Faundesk Log (empty)"
    val lines = _entries.value.joinToString("\n") { e ->
      val noteLine = if (e.notes.isNotBlank()) " — ${e.notes}" else ""
      "- [${e.ticketRef}] (${e.status.label} · ${e.priority.label}) ${e.title}$noteLine"
    }
    return "Crucible Ledger · Faundesk Log\n\n$lines"
  }

  private fun loadEntries(): List<FaundeskLogEntry> {
    val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
    return try {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id").trim()
          val title = obj.optString("title").trim()
          if (id.isBlank() || title.isBlank()) continue
          val created = obj.optLong("createdAtMs", System.currentTimeMillis())
          add(
            FaundeskLogEntry(
              id = id,
              ticketRef = obj.optString("ticketRef", "FD"),
              title = title,
              notes = obj.optString("notes"),
              status = FaundeskStatus.fromRaw(obj.optString("status")),
              priority = FaundeskPriority.fromRaw(obj.optString("priority")),
              createdAtMs = created,
              updatedAtMs = obj.optLong("updatedAtMs", created)
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun saveEntries(list: List<FaundeskLogEntry>) {
    val array = JSONArray()
    list.forEach { e ->
      array.put(
        JSONObject().apply {
          put("id", e.id)
          put("ticketRef", e.ticketRef)
          put("title", e.title)
          put("notes", e.notes)
          put("status", e.status.name)
          put("priority", e.priority.name)
          put("createdAtMs", e.createdAtMs)
          put("updatedAtMs", e.updatedAtMs)
        }
      )
    }
    prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
  }
}
