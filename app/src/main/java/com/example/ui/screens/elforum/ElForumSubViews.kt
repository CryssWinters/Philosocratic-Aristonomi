package com.example.ui.screens.elforum

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.elforum.BranchDef
import com.example.data.elforum.ConduitProvider
import com.example.data.elforum.ConduitTurn
import com.example.data.elforum.FolioEntry
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalArchivalPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.util.Locale

@Composable
fun BranchesDirectoryView(
  branches: List<BranchDef>,
  foliosByBranch: Map<String, Int>,
  onOpenBranch: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.paper),
    contentPadding = PaddingValues(bottom = 28.dp)
  ) {
    item {
      Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
        Text(
          text = "Each path corresponds to a defined branch of inquiry. Enter any unlisted path in the URL bar above to register a new branch immediately.",
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 16.sp,
          lineHeight = 22.sp,
          color = palette.mutedInk
        )
      }
      HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    }

    items(branches, key = { it.slug }) { branch ->
      val count = foliosByBranch[branch.slug] ?: 0
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenBranch(branch.slug) }
          .padding(horizontal = 18.dp, vertical = 14.dp)
          .testTag("branch_row_${branch.slug}")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "/${branch.slug}",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              color = palette.accent
            )
            if (branch.aliases.isNotEmpty()) {
              Text(
                text = "(/${branch.aliases.first()})",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = palette.mutedInk
              )
            }
            if (branch.isCustom) {
              Text(
                text = "CUSTOM",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = palette.link
              )
            }
          }
          Text(
            text = "$count ${if (count == 1) "folio" else "folios"}",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = palette.mutedInk
          )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = "${branch.title} — ${branch.shortLabel}",
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 21.sp,
          color = palette.ink
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = branch.definition,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 12.sp,
          lineHeight = 18.sp,
          color = palette.mutedInk
        )
      }
      HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    }
  }
}

@Composable
fun BranchDetailView(
  branch: BranchDef,
  branchFolios: List<FolioEntry>,
  allBranches: List<BranchDef>,
  onOpenBranch: (String) -> Unit,
  onOpenConduitWithPreset: (String) -> Unit,
  onInscribeInBranch: (String) -> Unit,
  onAddReply: (folioId: String, author: String, text: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  val titleBySlug = remember(allBranches) { allBranches.associate { it.slug to it.title } }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.paper),
    contentPadding = PaddingValues(bottom = 28.dp)
  ) {
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 16.dp)
      ) {
        Text(
          text = "/${branch.slug} · ${branch.shortLabel.uppercase(Locale.ROOT)}",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 11.sp,
          color = palette.accent
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = branch.title,
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 30.sp,
          color = palette.ink
        )
        if (branch.epigraph.isNotBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "“${branch.epigraph}”",
            fontFamily = CormorantGaramondFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = palette.mutedInk
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = branch.definition,
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 17.sp,
          lineHeight = 24.sp,
          color = palette.ink
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Scope: ${branch.scope}",
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 12.sp,
          lineHeight = 18.sp,
          color = palette.mutedInk
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
          Text(
            text = "Open in Conduit",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline,
            color = palette.accent,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { onOpenConduitWithPreset(branch.slug) }
              .padding(vertical = 6.dp)
              .testTag("branch_open_conduit_${branch.slug}")
          )
          Text(
            text = "Inscribe folio here",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            textDecoration = TextDecoration.Underline,
            color = palette.link,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { onInscribeInBranch(branch.slug) }
              .padding(vertical = 6.dp)
          )
        }
      }
      HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    }

    if (branch.guidingInquiries.isNotEmpty()) {
      item {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
          Text(
            text = "GUIDING INQUIRIES",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = palette.mutedInk
          )
          Spacer(modifier = Modifier.height(6.dp))
          branch.guidingInquiries.forEachIndexed { i, q ->
            Text(
              text = "${i + 1}. $q",
              fontFamily = CormorantGaramondFontFamily,
              fontSize = 16.sp,
              lineHeight = 22.sp,
              color = palette.ink,
              modifier = Modifier.padding(bottom = 4.dp)
            )
          }
        }
        HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
      }
    }

    if (branch.workingTerms.isNotEmpty() || branch.relatedSlugs.isNotEmpty()) {
      item {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
          if (branch.workingTerms.isNotEmpty()) {
            Text(
              text = "WORKING TERMS",
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 10.sp,
              letterSpacing = 1.sp,
              color = palette.mutedInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = branch.workingTerms.joinToString("  ·  "),
              fontFamily = CormorantGaramondFontFamily,
              fontSize = 15.sp,
              lineHeight = 22.sp,
              color = palette.ink
            )
          }
          if (branch.relatedSlugs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Related:",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                color = palette.mutedInk
              )
              branch.relatedSlugs.forEach { rel ->
                Text(
                  text = "/$rel",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  textDecoration = TextDecoration.Underline,
                  color = palette.link,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onOpenBranch(rel) }
                    .padding(vertical = 4.dp)
                )
              }
            }
          }
        }
        HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
      }
    }

    item {
      Text(
        text = "FOLIOS IN /${branch.slug.uppercase(Locale.ROOT)} (${branchFolios.size})",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 10.sp,
        letterSpacing = 1.sp,
        color = palette.mutedInk,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
      )
      HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    }

    if (branchFolios.isEmpty()) {
      item {
        Text(
          text = "No folios inscribed under this branch yet.",
          fontFamily = CormorantGaramondFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 15.sp,
          color = palette.mutedInk,
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
        )
      }
    } else {
      items(branchFolios, key = { it.id }) { folio ->
        FolioBroadsideCard(
          folio = folio,
          branchTitle = titleBySlug[folio.branchSlug] ?: folio.branchSlug,
          onSelectBranch = onOpenBranch,
          onAddReply = onAddReply
        )
      }
    }
  }
}

@Composable
fun UndefinedBranchFormView(
  slug: String,
  onSaveBranch: (
    slug: String,
    title: String,
    shortLabel: String,
    definition: String,
    scope: String,
    epigraph: String,
    inquiriesRaw: String,
    termsRaw: String
  ) -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  var title by remember(slug) { mutableStateOf(slug.replaceFirstChar { it.uppercase(Locale.ROOT) }) }
  var shortLabel by remember(slug) { mutableStateOf("") }
  var definition by remember(slug) { mutableStateOf("") }
  var scope by remember(slug) { mutableStateOf("") }
  var epigraph by remember(slug) { mutableStateOf("") }
  var inquiries by remember(slug) { mutableStateOf("") }
  var terms by remember(slug) { mutableStateOf("") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(palette.paper)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 18.dp, vertical = 18.dp)
      .testTag("undefined_branch_form")
  ) {
    Text(
      text = "/$slug is not yet registered",
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      color = palette.accent
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Define this branch",
      fontFamily = CormorantGaramondFontFamily,
      fontSize = 28.sp,
      color = palette.ink
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Saved locally on this device so /$slug opens immediately on future visits.",
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 12.sp,
      color = palette.mutedInk
    )
    Spacer(modifier = Modifier.height(16.dp))

    ArchivalField(label = "Title", value = title, onValueChange = { title = it }, placeholder = "e.g. Cartography")
    ArchivalField(label = "Short Label", value = shortLabel, onValueChange = { shortLabel = it }, placeholder = "e.g. Scale & Margin")
    ArchivalField(label = "Formal Definition", value = definition, onValueChange = { definition = it }, placeholder = "Concise working definition…", minLines = 2)
    ArchivalField(label = "Scope", value = scope, onValueChange = { scope = it }, placeholder = "Topics, limits, primary material…")
    ArchivalField(label = "Epigraph (optional)", value = epigraph, onValueChange = { epigraph = it }, placeholder = "A guiding line…")
    ArchivalField(label = "Guiding Inquiries (one per line)", value = inquiries, onValueChange = { inquiries = it }, placeholder = "Question one\nQuestion two", minLines = 2)
    ArchivalField(label = "Working Terms (comma-separated)", value = terms, onValueChange = { terms = it }, placeholder = "Scale, Projection, Datum")

    Spacer(modifier = Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
      Text(
        text = "Register /$slug",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        textDecoration = TextDecoration.Underline,
        color = palette.accent,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable {
            onSaveBranch(slug, title, shortLabel, definition, scope, epigraph, inquiries, terms)
          }
          .padding(vertical = 8.dp)
          .testTag("define_branch_submit")
      )
      Text(
        text = "Return to Branches",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 13.sp,
        color = palette.mutedInk,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable(onClick = onCancel)
          .padding(vertical = 8.dp)
      )
    }
  }
}

@Composable
fun ActiveConduitView(
  systemInstructions: String,
  provider: ConduitProvider,
  grokConfigured: Boolean,
  activeBranchSlug: String,
  branches: List<BranchDef>,
  turns: List<ConduitTurn>,
  isLoading: Boolean,
  errorMessage: String?,
  onUpdateInstructions: (String) -> Unit,
  onSelectProvider: (ConduitProvider) -> Unit,
  onApplyBranchPreset: (String) -> Unit,
  onSendMessage: (String) -> Unit,
  onTranscribeTurn: (ConduitTurn) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  var showInstructions by remember { mutableStateOf(false) }
  var draft by remember { mutableStateOf("") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(palette.paper)
      .testTag("elforum_conduit_view")
  ) {
    // Provider & system instructions hairline strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ConduitProvider.entries.forEach { p ->
          val selected = provider == p
          Text(
            text = if (p == ConduitProvider.GROK && !grokConfigured) "${p.label} (no key)" else p.label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textDecoration = if (selected) TextDecoration.Underline else TextDecoration.None,
            color = if (selected) palette.accent else palette.mutedInk,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { onSelectProvider(p) }
              .padding(vertical = 4.dp)
          )
        }
      }

      Text(
        text = if (showInstructions) "Hide directive" else "System directive",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp,
        textDecoration = TextDecoration.Underline,
        color = palette.link,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable { showInstructions = !showInstructions }
          .padding(vertical = 4.dp)
          .testTag("conduit_toggle_instructions")
      )
    }

    AnimatedVisibility(visible = showInstructions) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(palette.surface)
          .padding(horizontal = 18.dp, vertical = 12.dp)
      ) {
        Text(
          text = "LIVE SYSTEM INSTRUCTIONS",
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 10.sp,
          letterSpacing = 0.9.sp,
          color = palette.mutedInk
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          branches.forEach { b ->
            Text(
              text = "/${b.slug}",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              textDecoration = if (b.slug == activeBranchSlug) TextDecoration.Underline else TextDecoration.None,
              color = if (b.slug == activeBranchSlug) palette.accent else palette.mutedInk,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onApplyBranchPreset(b.slug) }
                .padding(vertical = 4.dp)
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(palette.paper)
            .padding(10.dp)
        ) {
          BasicTextField(
            value = systemInstructions,
            onValueChange = onUpdateInstructions,
            textStyle = LocalTextStyle.current.copy(
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = palette.ink
            ),
            cursorBrush = SolidColor(palette.accent),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("conduit_instructions_input")
          )
        }
      }
    }
    HorizontalDivider(color = palette.rule, thickness = 0.8.dp)

    if (!errorMessage.isNullOrBlank()) {
      Text(
        text = errorMessage,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 12.sp,
        color = palette.accent,
        modifier = Modifier
          .fillMaxWidth()
          .background(palette.surfaceAlt)
          .padding(horizontal = 18.dp, vertical = 10.dp)
      )
      HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    }

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentPadding = PaddingValues(vertical = 12.dp)
    ) {
      if (turns.isEmpty()) {
        item {
          Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            Text(
              text = "Active branch: /$activeBranchSlug",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = palette.accent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Test hypotheses directly against the live system directive above. Any exchange can be transcribed into a public folio in one tap.",
              fontFamily = CormorantGaramondFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 16.sp,
              lineHeight = 22.sp,
              color = palette.mutedInk
            )
          }
        }
      } else {
        items(turns, key = { it.id }) { turn ->
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp, vertical = 10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${turn.providerLabel.uppercase(Locale.ROOT)} · /${turn.branchSlug}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (turn.role == "user") palette.mutedInk else palette.accent
              )
              if (turn.role == "assistant") {
                val alreadySaved = turn.transcribedFolioId != null
                Text(
                  text = if (alreadySaved) "Transcribed" else "Transcribe to Folio",
                  fontFamily = PlusJakartaSansFontFamily,
                  fontSize = 11.sp,
                  textDecoration = if (alreadySaved) TextDecoration.None else TextDecoration.Underline,
                  color = if (alreadySaved) palette.mutedInk else palette.link,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(enabled = !alreadySaved) { onTranscribeTurn(turn) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("conduit_transcribe_${turn.id}")
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = turn.text,
              fontFamily = CormorantGaramondFontFamily,
              fontSize = 16.sp,
              lineHeight = 23.sp,
              color = palette.ink
            )
          }
          HorizontalDivider(color = palette.rule, thickness = 0.6.dp)
        }
      }

      if (isLoading) {
        item {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            CircularProgressIndicator(
              color = palette.accent,
              strokeWidth = 1.5.dp,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = "Awaiting ${provider.label}…",
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp,
              color = palette.mutedInk
            )
          }
        }
      }
    }

    HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(palette.surface)
        .padding(horizontal = 18.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      BasicTextField(
        value = draft,
        onValueChange = { draft = it },
        maxLines = 4,
        textStyle = LocalTextStyle.current.copy(
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 13.sp,
          color = palette.ink
        ),
        cursorBrush = SolidColor(palette.accent),
        decorationBox = { inner ->
          if (draft.isBlank()) {
            Text(
              text = "Pose an inquiry to Conduit…",
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 13.sp,
              color = palette.mutedInk
            )
          }
          inner()
        },
        modifier = Modifier
          .weight(1f)
          .testTag("conduit_message_input")
      )
      Text(
        text = "Send",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (draft.isNotBlank() && !isLoading) palette.accent else palette.mutedInk,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable(enabled = draft.isNotBlank() && !isLoading) {
            onSendMessage(draft)
            draft = ""
          }
          .padding(horizontal = 6.dp, vertical = 6.dp)
          .testTag("conduit_send_button")
      )
    }
  }
}

@Composable
fun ArchivalField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  minLines: Int = 1,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  Column(modifier = modifier.fillMaxWidth().padding(bottom = 12.dp)) {
    Text(
      text = label.uppercase(Locale.ROOT),
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 10.sp,
      letterSpacing = 0.8.sp,
      color = palette.mutedInk
    )
    Spacer(modifier = Modifier.height(4.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(palette.surface)
        .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        minLines = minLines,
        textStyle = LocalTextStyle.current.copy(
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = palette.ink
        ),
        cursorBrush = SolidColor(palette.accent),
        decorationBox = { inner ->
          if (value.isBlank()) {
            Text(
              text = placeholder,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 13.sp,
              color = palette.mutedInk
            )
          }
          inner()
        },
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}
