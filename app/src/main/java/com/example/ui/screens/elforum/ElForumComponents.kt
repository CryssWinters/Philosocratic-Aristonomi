package com.example.ui.screens.elforum

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.elforum.ElForumRoute
import com.example.data.elforum.FolioEntry
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalArchivalPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UrlSounderBar(
  currentPath: String,
  canGoBack: Boolean,
  canGoForward: Boolean,
  isDarkPaper: Boolean,
  isSoundMuted: Boolean,
  onNavigate: (String) -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReload: () -> Unit,
  onToggleSound: () -> Unit,
  onTogglePaperMode: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  var urlDraft by remember(currentPath) { mutableStateOf(currentPath) }

  LaunchedEffect(currentPath) {
    urlDraft = currentPath
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(palette.surface)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onBack,
        enabled = canGoBack,
        modifier = Modifier.testTag("elforum_back_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = if (canGoBack) palette.ink else palette.rule,
          modifier = Modifier.size(16.dp)
        )
      }

      IconButton(
        onClick = onForward,
        enabled = canGoForward,
        modifier = Modifier.testTag("elforum_forward_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Forward",
          tint = if (canGoForward) palette.ink else palette.rule,
          modifier = Modifier.size(16.dp)
        )
      }

      IconButton(
        onClick = onReload,
        modifier = Modifier.testTag("elforum_reload_button")
      ) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = "Reload",
          tint = palette.mutedInk,
          modifier = Modifier.size(16.dp)
        )
      }

      // Clean simulated path input (no protocol prefix, no lock icon)
      Box(
        modifier = Modifier
          .weight(1f)
          .background(palette.paper)
          .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
      ) {
        BasicTextField(
          value = urlDraft,
          onValueChange = { urlDraft = it },
          singleLine = true,
          textStyle = LocalTextStyle.current.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = palette.ink
          ),
          cursorBrush = SolidColor(palette.accent),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
          keyboardActions = KeyboardActions(
            onGo = { onNavigate(urlDraft) }
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("elforum_url_input")
        )
      }

      IconButton(
        onClick = onToggleSound,
        modifier = Modifier.testTag("elforum_sound_toggle")
      ) {
        Icon(
          imageVector = if (isSoundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
          contentDescription = if (isSoundMuted) "Unmute navigation sound" else "Mute navigation sound",
          tint = if (isSoundMuted) palette.mutedInk else palette.accent,
          modifier = Modifier.size(16.dp)
        )
      }

      IconButton(
        onClick = onTogglePaperMode,
        modifier = Modifier.testTag("elforum_paper_toggle")
      ) {
        Icon(
          imageVector = if (isDarkPaper) Icons.Default.LightMode else Icons.Default.DarkMode,
          contentDescription = if (isDarkPaper) "Switch to light alabaster paper" else "Switch to dark iron gall ink",
          tint = palette.ink,
          modifier = Modifier.size(16.dp)
        )
      }
    }
    HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
  }
}

@Composable
fun BroadsideHeader(
  route: ElForumRoute,
  onNavigate: (String) -> Unit,
  onOpenExport: () -> Unit,
  onOpenCloudChambers: () -> Unit,
  onOpenFullScreenBrowser: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  val sectionHeading = when (route) {
    ElForumRoute.Ledger -> "Folios"
    ElForumRoute.Branches -> "Branches"
    is ElForumRoute.Branch -> route.slug.replaceFirstChar { it.uppercase(Locale.ROOT) }
    is ElForumRoute.UndefinedBranch -> "Define Branch"
    ElForumRoute.Conduit -> "Conduit"
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(palette.paper)
  ) {
    // Single-row 3-zone header: Zone 1 title | Zone 2 inline nav | Zone 3 export
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      // Zone 1: Editorial title (no domain prefix repeated)
      Text(
        text = sectionHeading,
        fontFamily = CormorantGaramondFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Normal,
        color = palette.ink,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false)
      )

      // Zone 2: Minimal inline text navigation
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        HeaderNavItem(
          label = "Ledger",
          selected = route is ElForumRoute.Ledger,
          onClick = { onNavigate("el.forum/ledger") },
          testTag = "elforum_nav_ledger"
        )
        HeaderNavItem(
          label = "Branches",
          selected = route is ElForumRoute.Branches || route is ElForumRoute.Branch,
          onClick = { onNavigate("el.forum/branches") },
          testTag = "elforum_nav_branches"
        )
        HeaderNavItem(
          label = "Conduit",
          selected = route is ElForumRoute.Conduit,
          onClick = { onNavigate("el.forum/conduit") },
          testTag = "elforum_nav_conduit"
        )
      }

      // Zone 3: Export action
      Text(
        text = "Export",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp,
        color = palette.accent,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable(onClick = onOpenExport)
          .padding(horizontal = 6.dp, vertical = 6.dp)
          .testTag("elforum_export_button")
      )
    }

    // Secondary line linking to full-screen browser and X close back to regular Forum
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "el.forum · Open broadside",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 10.sp,
        color = palette.mutedInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f)
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Forum",
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 10.sp,
          textDecoration = TextDecoration.Underline,
          color = palette.link,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onOpenCloudChambers)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("elforum_open_chambers_link")
        )
        IconButton(
          onClick = onOpenFullScreenBrowser,
          modifier = Modifier.testTag("elforum_open_browser_button")
        ) {
          Icon(
            imageVector = Icons.Default.OpenInFull,
            contentDescription = "Open full-screen browser",
            tint = palette.accent,
            modifier = Modifier.size(16.dp)
          )
        }
        IconButton(
          onClick = onOpenCloudChambers,
          modifier = Modifier.testTag("elforum_close_button")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close el.forum and stay on Forum",
            tint = palette.ink,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
    HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
  }
}

@Composable
private fun HeaderNavItem(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  val palette = LocalArchivalPalette.current
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 6.dp)
      .testTag(testTag)
  ) {
    Text(
      text = label,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 11.sp,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      color = if (selected) palette.ink else palette.mutedInk
    )
    if (selected) {
      Spacer(modifier = Modifier.height(2.dp))
      Box(
        modifier = Modifier
          .width(24.dp)
          .height(1.dp)
          .background(palette.ink)
      )
    }
  }
}

@Composable
fun FolioBroadsideCard(
  folio: FolioEntry,
  branchTitle: String,
  onSelectBranch: (String) -> Unit,
  onAddReply: (folioId: String, author: String, text: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalArchivalPalette.current
  var showReplies by remember(folio.id) { mutableStateOf(folio.replies.isNotEmpty()) }
  var replyDraft by remember(folio.id) { mutableStateOf("") }
  var authorDraft by remember(folio.id) { mutableStateOf("Reader") }

  val dateText = remember(folio.createdAtMs) {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(folio.createdAtMs))
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(palette.paper)
      .padding(horizontal = 18.dp, vertical = 16.dp)
      .testTag("folio_card_${folio.accessionNo}")
  ) {
    // Unboxed metadata row with hairline text separators
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = folio.accessionNo,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        color = palette.accent
      )
      Text(text = "·", color = palette.rule, fontSize = 11.sp)
      Text(
        text = folio.genre.label.uppercase(Locale.ROOT),
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
        color = palette.mutedInk
      )
      Text(text = "·", color = palette.rule, fontSize = 11.sp)
      Text(
        text = branchTitle,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp,
        textDecoration = TextDecoration.Underline,
        color = palette.link,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable { onSelectBranch(folio.branchSlug) }
      )
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = dateText,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        color = palette.mutedInk
      )
    }

    Spacer(modifier = Modifier.height(4.dp))

    Text(
      text = folio.title,
      fontFamily = CormorantGaramondFontFamily,
      fontSize = 23.sp,
      lineHeight = 27.sp,
      color = palette.ink
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Drop-cap archival body prose
    val trimmedBody = folio.body.trim()
    if (trimmedBody.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
      ) {
        Text(
          text = trimmedBody.first().uppercaseChar().toString(),
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 44.sp,
          lineHeight = 40.sp,
          color = palette.accent,
          modifier = Modifier.padding(end = 7.dp, top = 0.dp)
        )
        Text(
          text = trimmedBody.drop(1),
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 16.sp,
          lineHeight = 23.sp,
          color = palette.ink,
          modifier = Modifier
            .weight(1f)
            .padding(top = 2.dp)
        )
      }
    }

    // Optional italic marginalia (hairline top separator only—no thick left bar)
    if (folio.marginalia.isNotBlank()) {
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "Marginalia — ${folio.marginalia}",
        fontFamily = CormorantGaramondFontFamily,
        fontStyle = FontStyle.Italic,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = palette.mutedInk
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Inscribed by ${folio.author}",
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp,
        color = palette.mutedInk
      )

      Text(
        text = if (showReplies) {
          "Hide replies (${folio.replies.size})"
        } else {
          "Dialectic (${folio.replies.size})"
        },
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp,
        textDecoration = TextDecoration.Underline,
        color = palette.accent,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable { showReplies = !showReplies }
          .padding(horizontal = 4.dp, vertical = 4.dp)
          .testTag("folio_replies_toggle_${folio.accessionNo}")
      )
    }

    AnimatedVisibility(visible = showReplies) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp)
      ) {
        HorizontalDivider(color = palette.rule, thickness = 0.6.dp)
        Spacer(modifier = Modifier.height(8.dp))

        folio.replies.forEach { reply ->
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp)
          ) {
            Text(
              text = reply.author,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = palette.mutedInk
            )
            Text(
              text = reply.text,
              fontFamily = CormorantGaramondFontFamily,
              fontSize = 15.sp,
              lineHeight = 20.sp,
              color = palette.ink
            )
          }
        }

        // Minimal hairline reply composer
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          BasicTextField(
            value = replyDraft,
            onValueChange = { replyDraft = it },
            singleLine = false,
            maxLines = 3,
            textStyle = LocalTextStyle.current.copy(
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp,
              color = palette.ink
            ),
            cursorBrush = SolidColor(palette.accent),
            decorationBox = { inner ->
              if (replyDraft.isBlank()) {
                Text(
                  text = "Add a dialectic note…",
                  fontFamily = PlusJakartaSansFontFamily,
                  fontSize = 12.sp,
                  color = palette.mutedInk
                )
              }
              inner()
            },
            modifier = Modifier.weight(1f)
          )
          Text(
            text = "Post",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (replyDraft.isNotBlank()) palette.accent else palette.mutedInk,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(enabled = replyDraft.isNotBlank()) {
                onAddReply(folio.id, authorDraft, replyDraft)
                replyDraft = ""
              }
              .padding(horizontal = 6.dp, vertical = 4.dp)
          )
        }
      }
    }
  }
  HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
}

@Composable
fun ExportDossierDialog(
  compactPrompt: String,
  markdownDossier: String,
  jsonExport: String,
  onDismiss: () -> Unit
) {
  val palette = LocalArchivalPalette.current
  val context = LocalContext.current
  var selectedTab by remember { mutableStateOf(0) } // 0 Prompt, 1 Markdown, 2 JSON
  var copiedNotice by remember { mutableStateOf<String?>(null) }

  val payload = when (selectedTab) {
    0 -> compactPrompt
    1 -> markdownDossier
    else -> jsonExport
  }
  val formatName = when (selectedTab) {
    0 -> "Compact Prompt"
    1 -> "Markdown Dossier"
    else -> "JSON"
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.paper,
    titleContentColor = palette.ink,
    textContentColor = palette.ink,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Share / Export Archive",
          fontFamily = CormorantGaramondFontFamily,
          fontSize = 22.sp,
          color = palette.ink
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close export dialog",
            tint = palette.mutedInk,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          listOf("Prompt", "Markdown", "JSON").forEachIndexed { idx, label ->
            Column(
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable {
                  selectedTab = idx
                  copiedNotice = null
                }
                .padding(vertical = 4.dp)
            ) {
              Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selectedTab == idx) palette.accent else palette.mutedInk
              )
              if (selectedTab == idx) {
                Box(
                  modifier = Modifier
                    .width(36.dp)
                    .height(1.dp)
                    .background(palette.accent)
                )
              }
            }
          }
        }
        HorizontalDivider(color = palette.rule, thickness = 0.8.dp)
        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(palette.surface)
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
        ) {
          Text(
            text = payload,
            fontFamily = if (selectedTab == 2) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = palette.ink
          )
        }

        if (copiedNotice != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = copiedNotice.orEmpty(),
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = palette.accent
          )
        }
      }
    },
    confirmButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(
          onClick = {
            copyToClipboard(context, "Affect Warrant $formatName", payload)
            copiedNotice = "Copied $formatName to clipboard."
          },
          modifier = Modifier.testTag("elforum_export_copy_button")
        ) {
          Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text("Copy", fontFamily = PlusJakartaSansFontFamily, color = palette.accent)
        }
        TextButton(
          onClick = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, "Affect Warrant — $formatName")
              putExtra(Intent.EXTRA_TEXT, payload)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share $formatName"))
          },
          modifier = Modifier.testTag("elforum_export_share_button")
        ) {
          Icon(
            imageVector = Icons.Default.Share,
            contentDescription = null,
            tint = palette.ink,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text("Share", fontFamily = PlusJakartaSansFontFamily, color = palette.ink)
        }
      }
    },
    dismissButton = {}
  )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
