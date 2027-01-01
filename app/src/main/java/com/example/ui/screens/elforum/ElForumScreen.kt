package com.example.ui.screens.elforum

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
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
import com.example.data.elforum.ElForumRoute
import com.example.data.elforum.FolioEntry
import com.example.data.elforum.FolioGenre
import com.example.ui.theme.ArchivalBroadsideTheme
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalArchivalPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.viewmodel.ElForumViewModel

@Composable
fun ElForumScreen(
  viewModel: ElForumViewModel,
  onOpenCloudChambers: () -> Unit,
  onOpenFullScreenBrowser: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onOpenCloudChambers)
  val darkPaper by viewModel.darkPaperMode.collectAsState()
  val soundMuted by viewModel.soundMuted.collectAsState()
  val currentPath by viewModel.currentPath.collectAsState()
  val canGoBack by viewModel.canGoBack.collectAsState()
  val canGoForward by viewModel.canGoForward.collectAsState()
  val route by viewModel.currentRoute.collectAsState()
  val branches by viewModel.allBranches.collectAsState()
  val folios by viewModel.folios.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val selectedGenre by viewModel.selectedGenre.collectAsState()
  val selectedLetter by viewModel.selectedLetter.collectAsState()
  val selectedBranchFilter by viewModel.selectedBranchFilter.collectAsState()
  val systemInstructions by viewModel.systemInstructions.collectAsState()
  val conduitProvider by viewModel.conduitProvider.collectAsState()
  val conduitBranchSlug by viewModel.conduitBranchSlug.collectAsState()
  val conduitTurns by viewModel.conduitTurns.collectAsState()
  val conduitLoading by viewModel.conduitLoading.collectAsState()
  val conduitError by viewModel.conduitError.collectAsState()
  val statusNotice by viewModel.statusNotice.collectAsState()

  var showExportDialog by remember { mutableStateOf(false) }
  var showComposer by remember { mutableStateOf(false) }
  var composerBranchSlug by remember { mutableStateOf("philosophy") }

  val filteredFolios by remember(folios, searchQuery, selectedGenre, selectedLetter, selectedBranchFilter) {
    derivedStateOf {
      val q = searchQuery.trim().lowercase()
      folios.filter { f ->
        (selectedGenre == null || f.genre == selectedGenre) &&
          (selectedBranchFilter == null || f.branchSlug == selectedBranchFilter) &&
          (selectedLetter == null || f.title.firstOrNull()?.uppercaseChar() == selectedLetter) &&
          (q.isEmpty() ||
            f.title.lowercase().contains(q) ||
            f.body.lowercase().contains(q) ||
            f.marginalia.lowercase().contains(q) ||
            f.accessionNo.lowercase().contains(q) ||
            f.branchSlug.lowercase().contains(q))
      }
    }
  }

  val foliosByBranch by remember(folios) {
    derivedStateOf { folios.groupingBy { it.branchSlug }.eachCount() }
  }

  ArchivalBroadsideTheme(darkPaper = darkPaper) {
    val palette = LocalArchivalPalette.current
    Column(
      modifier = modifier
        .fillMaxSize()
        .background(palette.paper)
        .testTag("elforum_root_screen")
    ) {
      UrlSounderBar(
        currentPath = currentPath,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        isDarkPaper = darkPaper,
        isSoundMuted = soundMuted,
        onNavigate = viewModel::navigate,
        onBack = viewModel::goBack,
        onForward = viewModel::goForward,
        onReload = viewModel::reload,
        onToggleSound = viewModel::toggleSoundMuted,
        onTogglePaperMode = viewModel::toggleDarkPaperMode
      )

      BroadsideHeader(
        route = route,
        onNavigate = viewModel::navigate,
        onOpenExport = { showExportDialog = true },
        onOpenCloudChambers = onOpenCloudChambers,
        onOpenFullScreenBrowser = onOpenFullScreenBrowser
      )

      if (!statusNotice.isNullOrBlank()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(palette.surfaceAlt)
            .padding(horizontal = 18.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = statusNotice.orEmpty(),
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = palette.ink,
            modifier = Modifier.weight(1f)
          )
          Text(
            text = "Dismiss",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            textDecoration = TextDecoration.Underline,
            color = palette.mutedInk,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = viewModel::clearStatusNotice)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
        HorizontalDivider(color = palette.rule, thickness = 0.6.dp)
      }

      when (val r = route) {
        ElForumRoute.Ledger -> {
          LedgerView(
            folios = filteredFolios,
            branches = branches,
            searchQuery = searchQuery,
            selectedGenre = selectedGenre,
            selectedLetter = selectedLetter,
            selectedBranchSlug = selectedBranchFilter,
            showComposer = showComposer,
            defaultBranchSlug = composerBranchSlug,
            onToggleComposer = { showComposer = !showComposer },
            onSearchChange = viewModel::setSearchQuery,
            onToggleGenre = viewModel::toggleGenreFilter,
            onToggleLetter = viewModel::toggleLetterFilter,
            onToggleBranchFilter = viewModel::setBranchFilter,
            onClearFilters = viewModel::clearLedgerFilters,
            onOpenBranch = { slug -> viewModel.navigate("el.forum/$slug") },
            onInscribe = { title, genre, branchSlug, body, marginalia, author ->
              val created = viewModel.inscribeFolio(title, genre, branchSlug, body, marginalia, author)
              if (created != null) showComposer = false
            },
            onAddReply = viewModel::addReply,
            modifier = Modifier.weight(1f)
          )
        }

        ElForumRoute.Branches -> {
          BranchesDirectoryView(
            branches = branches,
            foliosByBranch = foliosByBranch,
            onOpenBranch = { slug -> viewModel.navigate("el.forum/$slug") },
            modifier = Modifier.weight(1f)
          )
        }

        is ElForumRoute.Branch -> {
          val branch = branches.firstOrNull { it.slug == r.slug }
          if (branch != null) {
            BranchDetailView(
              branch = branch,
              branchFolios = folios.filter { it.branchSlug == branch.slug },
              allBranches = branches,
              onOpenBranch = { slug -> viewModel.navigate("el.forum/$slug") },
              onOpenConduitWithPreset = viewModel::applyBranchPresetToConduit,
              onInscribeInBranch = { slug ->
                composerBranchSlug = slug
                showComposer = true
                viewModel.navigate("el.forum/ledger")
              },
              onAddReply = viewModel::addReply,
              modifier = Modifier.weight(1f)
            )
          } else {
            UndefinedBranchFormView(
              slug = r.slug,
              onSaveBranch = { s, t, l, d, sc, ep, inq, trm ->
                viewModel.defineCustomBranch(s, t, l, d, sc, ep, inq, trm)
              },
              onCancel = { viewModel.navigate("el.forum/branches") },
              modifier = Modifier.weight(1f)
            )
          }
        }

        is ElForumRoute.UndefinedBranch -> {
          UndefinedBranchFormView(
            slug = r.slug,
            onSaveBranch = { s, t, l, d, sc, ep, inq, trm ->
              viewModel.defineCustomBranch(s, t, l, d, sc, ep, inq, trm)
            },
            onCancel = { viewModel.navigate("el.forum/branches") },
            modifier = Modifier.weight(1f)
          )
        }

        ElForumRoute.Conduit -> {
          ActiveConduitView(
            systemInstructions = systemInstructions,
            provider = conduitProvider,
            grokConfigured = viewModel.grokConfigured,
            activeBranchSlug = conduitBranchSlug,
            branches = branches,
            turns = conduitTurns,
            isLoading = conduitLoading,
            errorMessage = conduitError,
            onUpdateInstructions = viewModel::updateSystemInstructions,
            onSelectProvider = viewModel::setConduitProvider,
            onApplyBranchPreset = viewModel::applyBranchPresetToConduit,
            onSendMessage = viewModel::sendConduitMessage,
            onTranscribeTurn = viewModel::transcribeTurnToFolio,
            modifier = Modifier.weight(1f)
          )
        }
      }

      if (showExportDialog) {
        ExportDossierDialog(
          compactPrompt = viewModel.buildCompactPromptExport(),
          markdownDossier = viewModel.buildMarkdownExport(),
          jsonExport = viewModel.buildJsonExport(),
          onDismiss = { showExportDialog = false }
        )
      }
    }
  }
}

@Composable
private fun LedgerView(
  folios: List<FolioEntry>,
  branches: List<BranchDef>,
  searchQuery: String,
  selectedGenre: FolioGenre?,
  selectedLetter: Char?,
  selectedBranchSlug: String?,
  showComposer: Boolean,
  defaultBranchSlug: String,
  onToggleComposer: () -> Unit,
  onSearchChange: (String) -> Unit,
  onToggleGenre: (FolioGenre?) -> Unit,
  onToggleLetter: (Char?) -> Unit,
  onToggleBranchFilter: (String?) -> Unit,
  onClearFilters: () -> Unit,
  onOpenBranch: (String) -> Unit,
  onInscribe: (String, FolioGenre, String, String, String, String) -> Unit,
  onAddReply: (String, String, String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  val titleBySlug = remember(branches) { branches.associate { it.slug to it.title } }
  val alphabet = remember { ('A'..'Z').toList() }

  var draftTitle by remember { mutableStateOf("") }
  var draftBody by remember { mutableStateOf("") }
  var draftMarginalia by remember { mutableStateOf("") }
  var draftAuthor by remember { mutableStateOf("Reader") }
  var draftGenre by remember { mutableStateOf(FolioGenre.INQUIRY) }
  var draftBranch by remember(defaultBranchSlug) { mutableStateOf(defaultBranchSlug) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.paper),
    contentPadding = PaddingValues(bottom = 28.dp)
  ) {
    // Search & Inscribe toggle bar
    item {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .background(palette.surface)
              .padding(horizontal = 10.dp, vertical = 9.dp)
          ) {
            BasicTextField(
              value = searchQuery,
              onValueChange = onSearchChange,
              singleLine = true,
              textStyle = LocalTextStyle.current.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                color = palette.ink
              ),
              cursorBrush = SolidColor(palette.accent),
              decorationBox = { inner ->
                if (searchQuery.isBlank()) {
                  Text(
                    text = "Search folios, accession numbers, marginalia…",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = palette.mutedInk
                  )
                }
                inner()
              },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("elforum_search_input")
            )
          }

          Text(
            text = if (showComposer) "Close" else "Inscribe",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline,
            color = palette.accent,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onToggleComposer)
              .padding(horizontal = 4.dp, vertical = 6.dp)
              .testTag("elforum_inscribe_toggle")
          )
        }

        // Collapsible Inscribe Folio form
        AnimatedVisibility(visible = showComposer) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 12.dp)
              .background(palette.surface)
              .padding(14.dp)
          ) {
            Text(
              text = "INSCRIBE NEW FOLIO",
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 10.sp,
              letterSpacing = 0.9.sp,
              color = palette.mutedInk
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Genre selector (hairline underline style, zero pills)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              FolioGenre.entries.forEach { g ->
                Text(
                  text = g.label,
                  fontFamily = PlusJakartaSansFontFamily,
                  fontSize = 11.sp,
                  fontWeight = if (draftGenre == g) FontWeight.SemiBold else FontWeight.Normal,
                  textDecoration = if (draftGenre == g) TextDecoration.Underline else TextDecoration.None,
                  color = if (draftGenre == g) palette.accent else palette.mutedInk,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { draftGenre = g }
                    .padding(vertical = 4.dp)
                )
              }
            }

            // Branch selector
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              branches.forEach { b ->
                Text(
                  text = "/${b.slug}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  textDecoration = if (draftBranch == b.slug) TextDecoration.Underline else TextDecoration.None,
                  color = if (draftBranch == b.slug) palette.link else palette.mutedInk,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { draftBranch = b.slug }
                    .padding(vertical = 4.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
            ArchivalField(label = "Title", value = draftTitle, onValueChange = { draftTitle = it }, placeholder = "Folio heading…")
            ArchivalField(label = "Body", value = draftBody, onValueChange = { draftBody = it }, placeholder = "Write archival prose…", minLines = 3)
            ArchivalField(label = "Marginalia (optional)", value = draftMarginalia, onValueChange = { draftMarginalia = it }, placeholder = "Side note, source, or ratio…")
            ArchivalField(label = "Signed", value = draftAuthor, onValueChange = { draftAuthor = it }, placeholder = "Reader")

            Text(
              text = "Publish to Ledger",
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              textDecoration = TextDecoration.Underline,
              color = palette.accent,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable {
                  onInscribe(draftTitle, draftGenre, draftBranch, draftBody, draftMarginalia, draftAuthor)
                  if (draftTitle.isNotBlank() && draftBody.isNotBlank()) {
                    draftTitle = ""
                    draftBody = ""
                    draftMarginalia = ""
                  }
                }
                .padding(vertical = 6.dp)
                .testTag("elforum_inscribe_submit")
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Genre filter line
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "All",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = if (selectedGenre == null) FontWeight.SemiBold else FontWeight.Normal,
            textDecoration = if (selectedGenre == null) TextDecoration.Underline else TextDecoration.None,
            color = if (selectedGenre == null) palette.ink else palette.mutedInk,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { onToggleGenre(null) }
              .padding(vertical = 2.dp)
          )
          FolioGenre.entries.forEach { genre ->
            val active = selectedGenre == genre
            Text(
              text = genre.label,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 11.sp,
              fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
              textDecoration = if (active) TextDecoration.Underline else TextDecoration.None,
              color = if (active) palette.accent else palette.mutedInk,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onToggleGenre(genre) }
                .padding(vertical = 2.dp)
                .testTag("filter_genre_${genre.name.lowercase()}")
            )
          }
          if (selectedGenre != null || selectedLetter != null || selectedBranchSlug != null || searchQuery.isNotBlank()) {
            Text(
              text = "Reset",
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 10.sp,
              color = palette.link,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onClearFilters)
                .padding(horizontal = 4.dp, vertical = 2.dp)
            )
          }
        }

        // Branch filter line
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          branches.forEach { b ->
            val active = selectedBranchSlug == b.slug
            Text(
              text = "/${b.slug}",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              textDecoration = if (active) TextDecoration.Underline else TextDecoration.None,
              color = if (active) palette.link else palette.mutedInk,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onToggleBranchFilter(b.slug) }
                .padding(vertical = 2.dp)
            )
          }
        }

        // A–Z lexicon strip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          alphabet.forEach { letter ->
            val active = selectedLetter == letter
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onToggleLetter(letter) }
                .padding(horizontal = 3.dp, vertical = 2.dp)
            ) {
              Text(
                text = letter.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                textDecoration = if (active) TextDecoration.Underline else TextDecoration.None,
                color = if (active) palette.accent else palette.mutedInk
              )
            }
          }
        }
      }
      HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
    }

    if (folios.isEmpty()) {
      item {
        Text(
          text = "No folios match the current filter.",
          fontFamily = CormorantGaramondFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 16.sp,
          color = palette.mutedInk,
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 24.dp)
        )
      }
    } else {
      items(folios, key = { it.id }) { folio ->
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
