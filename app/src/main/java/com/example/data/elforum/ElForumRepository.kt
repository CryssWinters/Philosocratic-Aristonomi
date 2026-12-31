package com.example.data.elforum

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

private const val PREFS_NAME = "affect_warrant_elforum_store"
private const val KEY_CUSTOM_BRANCHES = "custom_branches_json"
private const val KEY_FOLIOS = "folios_json"
private const val KEY_SYSTEM_INSTRUCTIONS = "conduit_system_instructions"
private const val KEY_DARK_PAPER = "dark_paper_mode"
private const val KEY_SOUND_MUTED = "sound_muted"
private const val KEY_LAST_PATH = "last_path"
private const val KEY_NEXT_ACCESSION = "next_accession_number"

class ElForumRepository(context: Context) {

  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadDarkPaperMode(): Boolean = prefs.getBoolean(KEY_DARK_PAPER, false)
  fun saveDarkPaperMode(dark: Boolean) {
    prefs.edit().putBoolean(KEY_DARK_PAPER, dark).apply()
  }

  fun loadSoundMuted(): Boolean = prefs.getBoolean(KEY_SOUND_MUTED, false)
  fun saveSoundMuted(muted: Boolean) {
    prefs.edit().putBoolean(KEY_SOUND_MUTED, muted).apply()
  }

  fun loadLastPath(): String =
    prefs.getString(KEY_LAST_PATH, ElForumDefaults.DEFAULT_PATH)
      ?.takeIf { it.isNotBlank() } ?: ElForumDefaults.DEFAULT_PATH

  fun saveLastPath(path: String) {
    prefs.edit().putString(KEY_LAST_PATH, path).apply()
  }

  fun loadSystemInstructions(): String =
    prefs.getString(KEY_SYSTEM_INSTRUCTIONS, ElForumDefaults.DEFAULT_SYSTEM_INSTRUCTIONS)
      ?.takeIf { it.isNotBlank() } ?: ElForumDefaults.DEFAULT_SYSTEM_INSTRUCTIONS

  fun saveSystemInstructions(instructions: String) {
    prefs.edit().putString(KEY_SYSTEM_INSTRUCTIONS, instructions).apply()
  }

  fun loadNextAccessionNumber(fallbackCount: Int): Int =
    prefs.getInt(KEY_NEXT_ACCESSION, fallbackCount + 1).coerceAtLeast(1)

  fun saveNextAccessionNumber(value: Int) {
    prefs.edit().putInt(KEY_NEXT_ACCESSION, value).apply()
  }

  fun loadCustomBranches(): List<BranchDef> {
    val raw = prefs.getString(KEY_CUSTOM_BRANCHES, null) ?: return emptyList()
    return try {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val slug = obj.optString("slug").trim().lowercase()
          val title = obj.optString("title").trim()
          if (slug.isBlank() || title.isBlank()) continue
          add(
            BranchDef(
              slug = slug,
              title = title,
              shortLabel = obj.optString("shortLabel", "Custom Branch").ifBlank { "Custom Branch" },
              definition = obj.optString("definition"),
              scope = obj.optString("scope"),
              epigraph = obj.optString("epigraph"),
              guidingInquiries = obj.optJSONArray("guidingInquiries").toStringList(),
              workingTerms = obj.optJSONArray("workingTerms").toStringList(),
              relatedSlugs = obj.optJSONArray("relatedSlugs").toStringList(),
              aliases = obj.optJSONArray("aliases").toStringList(),
              isCustom = true
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveCustomBranches(branches: List<BranchDef>) {
    val array = JSONArray()
    branches.filter { it.isCustom }.forEach { b ->
      array.put(branchToJson(b))
    }
    prefs.edit().putString(KEY_CUSTOM_BRANCHES, array.toString()).apply()
  }

  fun loadFolios(): List<FolioEntry> {
    val raw = prefs.getString(KEY_FOLIOS, null) ?: return ElForumDefaults.seedFolios
    return try {
      val array = JSONArray(raw)
      val parsed = buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id").trim()
          val title = obj.optString("title").trim()
          val body = obj.optString("body").trim()
          if (id.isBlank() || title.isBlank() || body.isBlank()) continue

          val repliesArray = obj.optJSONArray("replies")
          val replies = buildList {
            if (repliesArray != null) {
              for (r in 0 until repliesArray.length()) {
                val rObj = repliesArray.optJSONObject(r) ?: continue
                val rText = rObj.optString("text").trim()
                if (rText.isBlank()) continue
                add(
                  FolioReply(
                    id = rObj.optString("id", "rep_${System.nanoTime()}"),
                    author = rObj.optString("author", "Reader").ifBlank { "Reader" },
                    text = rText,
                    timestampMs = rObj.optLong("timestampMs", System.currentTimeMillis())
                  )
                )
              }
            }
          }

          add(
            FolioEntry(
              id = id,
              accessionNo = obj.optString("accessionNo", "AW-0000"),
              title = title,
              genre = FolioGenre.fromNameOrDefault(obj.optString("genre")),
              branchSlug = obj.optString("branchSlug", "philosophy").lowercase(),
              body = body,
              marginalia = obj.optString("marginalia"),
              author = obj.optString("author", "Reader").ifBlank { "Reader" },
              createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
              replies = replies
            )
          )
        }
      }
      if (parsed.isEmpty()) ElForumDefaults.seedFolios else parsed
    } catch (_: Exception) {
      ElForumDefaults.seedFolios
    }
  }

  fun saveFolios(folios: List<FolioEntry>) {
    val array = JSONArray()
    folios.forEach { f ->
      array.put(folioToJson(f))
    }
    prefs.edit().putString(KEY_FOLIOS, array.toString()).apply()
  }

  fun buildCompactPrompt(
    systemInstructions: String,
    branches: List<BranchDef>,
    folios: List<FolioEntry>
  ): String {
    val branchSummary = branches.joinToString("; ") { "/${it.slug} (${it.shortLabel})" }
    val folioLines = folios.take(12).joinToString("\n") { f ->
      "- [${f.accessionNo} · ${f.genre.label} · /${f.branchSlug}] ${f.title}: ${f.body.take(180)}"
    }
    return buildString {
      appendLine("Affect Warrant — Handoff Brief")
      appendLine("Axiom: More to warrant the affect, not effects of a warrant.")
      appendLine("Constraint: Suggested tax raise cap is 0%–10%, never above.")
      appendLine()
      appendLine("Live System Instructions:")
      appendLine(systemInstructions.trim())
      appendLine()
      appendLine("Defined Branches (${branches.size}): $branchSummary")
      appendLine()
      appendLine("Recent Folios (${folios.size} total, showing up to 12):")
      appendLine(folioLines)
    }.trim()
  }

  fun buildMarkdownDossier(
    systemInstructions: String,
    branches: List<BranchDef>,
    folios: List<FolioEntry>
  ): String = buildString {
    appendLine("# Affect Warrant — Dossier")
    appendLine()
    appendLine("> \"More to warrant the affect, not effects of a warrant.\"")
    appendLine()
    appendLine("Fiscal framing: Suggested tax raise capped at **10%** (never above).")
    appendLine()
    appendLine("## Live System Instructions")
    appendLine()
    appendLine(systemInstructions.trim())
    appendLine()
    appendLine("## Branches (${branches.size})")
    appendLine()
    branches.forEach { b ->
      appendLine("### /${b.slug} — ${b.title} (${b.shortLabel})")
      appendLine(b.definition)
      if (b.scope.isNotBlank()) appendLine("- **Scope:** ${b.scope}")
      if (b.epigraph.isNotBlank()) appendLine("- **Epigraph:** *${b.epigraph}*")
      if (b.workingTerms.isNotEmpty()) appendLine("- **Terms:** ${b.workingTerms.joinToString(", ")}")
      if (b.guidingInquiries.isNotEmpty()) {
        appendLine("- **Inquiries:**")
        b.guidingInquiries.forEach { q -> appendLine("  - $q") }
      }
      appendLine()
    }
    appendLine("## Folios (${folios.size})")
    appendLine()
    folios.forEach { f ->
      appendLine("### ${f.accessionNo} — ${f.title}")
      appendLine("*${f.genre.label} · /${f.branchSlug} · ${f.author}*")
      appendLine()
      appendLine(f.body)
      if (f.marginalia.isNotBlank()) {
        appendLine()
        appendLine("> Marginalia: ${f.marginalia}")
      }
      if (f.replies.isNotEmpty()) {
        appendLine()
        appendLine("**Dialectic Replies:**")
        f.replies.forEach { r ->
          appendLine("- **${r.author}:** ${r.text}")
        }
      }
      appendLine()
    }
  }.trim()

  fun buildJsonExport(
    systemInstructions: String,
    branches: List<BranchDef>,
    folios: List<FolioEntry>
  ): String {
    val root = JSONObject().apply {
      put("project", "Affect Warrant")
      put("axiom", "More to warrant the affect, not effects of a warrant.")
      put("taxRaiseCapPercent", 10)
      put("exportedAtMs", System.currentTimeMillis())
      put("systemInstructions", systemInstructions)
      put("branches", JSONArray().apply {
        branches.forEach { put(branchToJson(it)) }
      })
      put("folios", JSONArray().apply {
        folios.forEach { put(folioToJson(it)) }
      })
    }
    return root.toString(2)
  }

  private fun branchToJson(b: BranchDef): JSONObject = JSONObject().apply {
    put("slug", b.slug)
    put("title", b.title)
    put("shortLabel", b.shortLabel)
    put("definition", b.definition)
    put("scope", b.scope)
    put("epigraph", b.epigraph)
    put("guidingInquiries", JSONArray(b.guidingInquiries))
    put("workingTerms", JSONArray(b.workingTerms))
    put("relatedSlugs", JSONArray(b.relatedSlugs))
    put("aliases", JSONArray(b.aliases))
    put("isCustom", b.isCustom)
  }

  private fun folioToJson(f: FolioEntry): JSONObject = JSONObject().apply {
    put("id", f.id)
    put("accessionNo", f.accessionNo)
    put("title", f.title)
    put("genre", f.genre.name)
    put("branchSlug", f.branchSlug)
    put("body", f.body)
    put("marginalia", f.marginalia)
    put("author", f.author)
    put("createdAtMs", f.createdAtMs)
    put("replies", JSONArray().apply {
      f.replies.forEach { r ->
        put(JSONObject().apply {
          put("id", r.id)
          put("author", r.author)
          put("text", r.text)
          put("timestampMs", r.timestampMs)
        })
      }
    })
  }

  private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return buildList {
      for (i in 0 until length()) {
        val item = optString(i).trim()
        if (item.isNotBlank()) add(item)
      }
    }
  }
}
