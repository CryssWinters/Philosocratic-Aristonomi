package com.example.data.elforum

enum class FolioGenre(val label: String) {
  QUALM("Qualm"),
  INQUIRY("Inquiry"),
  CONFESSION("Confession"),
  EPISTLE("Epistle");

  companion object {
    fun fromNameOrDefault(raw: String): FolioGenre =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
        ?: INQUIRY
  }
}

enum class ConduitProvider(val label: String) {
  GEMINI("Gemini"),
  GROK("Grok")
}

data class BranchDef(
  val slug: String,
  val title: String,
  val shortLabel: String,
  val definition: String,
  val scope: String,
  val epigraph: String,
  val guidingInquiries: List<String>,
  val workingTerms: List<String>,
  val relatedSlugs: List<String>,
  val aliases: List<String> = emptyList(),
  val isCustom: Boolean = false
)

data class FolioReply(
  val id: String,
  val author: String,
  val text: String,
  val timestampMs: Long
)

data class FolioEntry(
  val id: String,
  val accessionNo: String,
  val title: String,
  val genre: FolioGenre,
  val branchSlug: String,
  val body: String,
  val marginalia: String = "",
  val author: String = "Reader",
  val createdAtMs: Long,
  val replies: List<FolioReply> = emptyList()
)

data class ConduitTurn(
  val id: String,
  val role: String, // "user" or "assistant"
  val providerLabel: String,
  val branchSlug: String,
  val text: String,
  val timestampMs: Long,
  val transcribedFolioId: String? = null
)

sealed interface ElForumRoute {
  data object Ledger : ElForumRoute
  data object Branches : ElForumRoute
  data class Branch(val slug: String) : ElForumRoute
  data class UndefinedBranch(val slug: String) : ElForumRoute
  data object Conduit : ElForumRoute
}

object ElForumDefaults {

  const val DEFAULT_PATH = "el.forum/ledger"
  const val DEFAULT_SYSTEM_INSTRUCTIONS =
    "Respond as a careful archival interlocutor inside Affect Warrant. " +
      "Keep replies brief (2–4 crisp sentences unless asked to expand), " +
      "distinguish empirical observation from interpretation, cite limits plainly, " +
      "and keep civic tax discussions framed around a suggested raise capped at 10% (never above)."

  val coreBranches: List<BranchDef> = listOf(
    BranchDef(
      slug = "biology",
      title = "Biology",
      shortLabel = "Living Systems",
      definition = "The study of living organization, metabolic maintenance, adaptation, and the material constraints governing organisms and habitats.",
      scope = "Cellular repair, ecology, public health resilience, evolutionary trade-offs, and carrying capacity.",
      epigraph = "What persists in life does so by paying its thermodynamic debt before it borrows.",
      guidingInquiries = listOf(
        "Which public health buffers act like homeostatic feedback rather than late intervention?",
        "How do ecological baselines constrain long-horizon fiscal and infrastructure decisions?",
        "Where does adaptation break down when stress compounds faster than recovery?"
      ),
      workingTerms = listOf("Homeostasis", "Carrying Capacity", "Adaptive Lag", "Metabolic Reserve"),
      relatedSlugs = listOf("systems", "ethics", "physics")
    ),
    BranchDef(
      slug = "music",
      title = "Music",
      shortLabel = "Harmonic Ratio",
      definition = "The disciplined inquiry into pitch, interval, meter, tension, and resonance—how structured time organizes shared attention.",
      scope = "Acoustics, tuning systems, counterpoint, cadence, ensemble listening, and psychoacoustic clarity.",
      epigraph = "A pure fifth needs no proclamation; its beating slows until two voices agree on the air.",
      guidingInquiries = listOf(
        "How does resolution depend on prior tension rather than constant consonance?",
        "What distinguishes coordinated polyphony from competing noise in civic speech?",
        "Which ratios carry perceptual calm across different cultural tunings?"
      ),
      workingTerms = listOf("Just Fifth", "Cadence", "Counterpoint", "Overtones", "Syncopation"),
      relatedSlugs = listOf("mathematics", "physics", "linguistics"),
      aliases = listOf("musictheory")
    ),
    BranchDef(
      slug = "philosophy",
      title = "Philosophy",
      shortLabel = "First Principles",
      definition = "Critical examination of experience, warrant, evidence, and value—asking what justifies a felt claim before invoking its consequence.",
      scope = "Radical empiricism, phenomenology, epistemology, pragmatism, and civic justification.",
      epigraph = "More to warrant the affect, not effects of a warrant.",
      guidingInquiries = listOf(
        "When does an emotion reflect encountered reality versus a rehearsed narrative?",
        "What evidence is proportionate to a collective claim of necessity?",
        "How do we keep doubt productive rather than paralyzing?"
      ),
      workingTerms = listOf("Warrant", "Affect", "Phenomenon", "Falsifiability", "Pragmatic Test"),
      relatedSlugs = listOf("ethics", "linguistics", "history")
    ),
    BranchDef(
      slug = "physics",
      title = "Physics",
      shortLabel = "Matter & Energy",
      definition = "Quantitative description of motion, conservation laws, energy transfer, and irreversible entropy across physical scales.",
      scope = "Thermodynamics, grids, transport efficiency, materials, signal latency, and physical limits.",
      epigraph = "Policy negotiates with people; conservation laws do not negotiate back.",
      guidingInquiries = listOf(
        "Which energy and material bottlenecks limit optimistic infrastructure timelines?",
        "How do transmission losses reshape distributed versus centralized systems?",
        "What irreversible costs hide behind short-term efficiency gains?"
      ),
      workingTerms = listOf("Entropy", "Conservation", "Latency", "Thermal Margin", "Load Factor"),
      relatedSlugs = listOf("mathematics", "systems", "biology")
    ),
    BranchDef(
      slug = "mathematics",
      title = "Mathematics",
      shortLabel = "Formal Structure",
      definition = "The craft of exact structure, proportion, probability, proof, and bounded inference under stated axioms.",
      scope = "Bayesian updating, bounded optimization, distribution tails, ratios, and rate caps.",
      epigraph = "State the ceiling first; only inside clear bounds does proportion become legible.",
      guidingInquiries = listOf(
        "How do tail risks distort averages when budgeting across decades?",
        "What changes when a policy constraint is framed as a hard ceiling—such as a 10% raise cap?",
        "Where does false precision obscure genuine uncertainty?"
      ),
      workingTerms = listOf("Upper Bound", "Variance", "Invariant", "Proportionality", "Skew"),
      relatedSlugs = listOf("physics", "music", "systems")
    ),
    BranchDef(
      slug = "linguistics",
      title = "Linguistics",
      shortLabel = "Language & Meaning",
      definition = "The study of grammar, register, pragmatics, semantic drift, and how wording shapes what a public can actually inspect.",
      scope = "Lexical precision, ambiguity, translation, rhetorical framing, and archival notation.",
      epigraph = "When a term drifts quietly, arguments continue long after the subject has moved.",
      guidingInquiries = listOf(
        "Which public nouns conceal contested value judgments?",
        "How does plain archival prose alter disagreement compared with slogan language?",
        "What is lost when local idioms are compressed into administrative jargon?"
      ),
      workingTerms = listOf("Semantic Drift", "Register", "Indexical", "Pragmatics", "Gloss"),
      relatedSlugs = listOf("philosophy", "psychology", "history")
    ),
    BranchDef(
      slug = "psychology",
      title = "Psychology",
      shortLabel = "Mind & Attention",
      definition = "Empirical study of perception, memory, cognitive load, motivation, threat response, and habits of attention.",
      scope = "Attentional fatigue, bias mitigation, trust formation, grief, agency, and habit loops.",
      epigraph = "Fatigue mistakes repetition for consensus and volume for weight.",
      guidingInquiries = listOf(
        "How does information density affect whether readers revise an opinion?",
        "What signals build durable trust without triggering defensive reactance?",
        "Which cues help a person distinguish caution from avoidance?"
      ),
      workingTerms = listOf("Reactance", "Salience", "Attentional Load", "Calibration", "Trust Anchor"),
      relatedSlugs = listOf("linguistics", "ethics", "philosophy")
    ),
    BranchDef(
      slug = "ethics",
      title = "Ethics",
      shortLabel = "Duty & Trade-Off",
      definition = "Deliberation over fairness, responsibility, proportionality, consent, and how burdens are shared when goods conflict.",
      scope = "Civic equity, intergenerational stewardship, transparency, conflict of interest, and reciprocity.",
      epigraph = "Every allocation chooses whose silence is affordable; write the choice down plainly.",
      guidingInquiries = listOf(
        "Who bears the earliest cost of a reform whose payoff arrives years later?",
        "When does neutrality clarify a dispute, and when does it obscure real harm?",
        "What consent standards should govern public data and experimental policy?"
      ),
      workingTerms = listOf("Reciprocity", "Stewardship", "Proportionality", "Consent", "Externalities"),
      relatedSlugs = listOf("philosophy", "history", "biology")
    ),
    BranchDef(
      slug = "history",
      title = "History",
      shortLabel = "Recorded Time",
      definition = "Critical reading of primary records, institutional memory, recurring crises, and contingencies that shaped present defaults.",
      scope = "Archival provenance, fiscal precedent, institutional decay, reform cycles, and contested memory.",
      epigraph = "Archives do not dictate the next act; they keep us from pretending it has never been tried.",
      guidingInquiries = listOf(
        "Which past tax or commons compacts endured because benefits stayed visible?",
        "What records disappear first during rapid institutional transitions?",
        "How do hindsight summaries erase uncertainty felt by contemporaries?"
      ),
      workingTerms = listOf("Provenance", "Precedent", "Contingency", "Primary Record", "Cycle"),
      relatedSlugs = listOf("philosophy", "ethics", "linguistics")
    ),
    BranchDef(
      slug = "systems",
      title = "Systems",
      shortLabel = "Coupled Feedback",
      definition = "Analysis of feedback loops, bottlenecks, delays, incentives, and emergent behavior across linked human and technical networks.",
      scope = "Governance architecture, supply chains, fiscal feedback, resilience margins, and auditability.",
      epigraph = "A delay in feedback turns small corrections into violent oscillations.",
      guidingInquiries = listOf(
        "Where do measurement targets displace the outcomes they were meant to track?",
        "How much slack is needed before a tight network snaps under surprise?",
        "Which simple local rules scale without multiplying central oversight?"
      ),
      workingTerms = listOf("Feedback Delay", "Buffer Slack", "Goodhart Drift", "Coupling", "Audit Loop"),
      relatedSlugs = listOf("physics", "mathematics", "biology")
    )
  )

  val seedFolios: List<FolioEntry> = listOf(
    FolioEntry(
      id = "folio_seed_01",
      accessionNo = "AW-0001",
      title = "A Ceiling Clarifies Consent",
      genre = FolioGenre.INQUIRY,
      branchSlug = "mathematics",
      body = "Any suggested tax raise behaves differently once a hard ceiling—ten percent, never above—is fixed in advance. Taxpayers stop guessing at an open-ended drift and begin debating the concrete gap between the current baseline and what the increment would finance.",
      marginalia = "Compare bounded caps across municipal compacts where renewal requires published audit tables.",
      author = "Archivist",
      createdAtMs = 1_760_000_100_000L,
      replies = listOf(
        FolioReply(
          id = "rep_seed_01",
          author = "Reader",
          text = "Clarity lowers anxiety, though a ceiling still invites debate over which base the percentage applies to.",
          timestampMs = 1_760_002_400_000L
        )
      )
    ),
    FolioEntry(
      id = "folio_seed_02",
      accessionNo = "AW-0002",
      title = "Against Constant Consonance",
      genre = FolioGenre.CONFESSION,
      branchSlug = "music",
      body = "Early drafts of my notes read like unresolved drones—every contradiction smoothed away before it could ring. A fifth sounds steadier after the fourth actually rubs against it. Civic drafts deserve the same patience before a cadence.",
      marginalia = "3:2 ratio · listen via /music",
      author = "Editor",
      createdAtMs = 1_760_010_000_000L
    ),
    FolioEntry(
      id = "folio_seed_03",
      accessionNo = "AW-0003",
      title = "When Administrative Words Soften Cost",
      genre = FolioGenre.QUALM,
      branchSlug = "linguistics",
      body = "Phrases like 'recalibration' or 'efficiency adjustment' make budgets sound frictionless, yet someone still waits longer for transit or pays higher fees. Plain verbs force proposals to face lived arithmetic without hiding behind polite abstraction.",
      marginalia = "See also Working Term: Semantic Drift",
      author = "Correspondent",
      createdAtMs = 1_760_020_000_000L
    ),
    FolioEntry(
      id = "folio_seed_04",
      accessionNo = "AW-0004",
      title = "Letter on Public Buffers & Maintenance",
      genre = FolioGenre.EPISTLE,
      branchSlug = "systems",
      body = "Dear reader, the least glamorous line on any ledger is preventive maintenance. New ribbons draw applause; quiet reserves prevent cascading outages during lean seasons. If a bounded increment funds anything first, let it shorten the feedback delay between wear and repair.",
      marginalia = "Cross-reference: /biology (Homeostasis)",
      author = "Convenor",
      createdAtMs = 1_760_030_000_000L
    ),
    FolioEntry(
      id = "folio_seed_05",
      accessionNo = "AW-0005",
      title = "Provenance Before Persuasion",
      genre = FolioGenre.INQUIRY,
      branchSlug = "history",
      body = "Before debating whether an old civic pact succeeded, we owe ourselves its primary ledger—who paid, what changed within three years, and which records were quietly dropped when leadership turned over.",
      marginalia = "",
      author = "Reader",
      createdAtMs = 1_760_040_000_000L
    ),
    FolioEntry(
      id = "folio_seed_06",
      accessionNo = "AW-0006",
      title = "Warranting the Felt Claim",
      genre = FolioGenre.EPISTLE,
      branchSlug = "philosophy",
      body = "Feelings arrive faster than proofs. Rather than discarding them as bias or crowning them as dogma, examine what specific anchor called them forth—and test whether the same anchor holds under a skeptical observer's light.",
      marginalia = "Founding axiom · Affect Warrant",
      author = "Archivist",
      createdAtMs = 1_760_050_000_000L
    )
  )

  fun branchSystemPreset(branch: BranchDef): String =
    "You are conversing inside the ${branch.title} (${branch.shortLabel}) branch of Affect Warrant. " +
      "Working definition: ${branch.definition} " +
      "Scope: ${branch.scope} " +
      "Key terms to keep exact: ${branch.workingTerms.joinToString(", ")}. " +
      "Anchor your answers in concrete evidence, acknowledge counterarguments plainly, " +
      "and keep fiscal references within a suggested tax raise cap of 10% (never above)."
}
