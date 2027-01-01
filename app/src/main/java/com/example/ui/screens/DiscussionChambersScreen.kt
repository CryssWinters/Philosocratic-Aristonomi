package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConventionDispatch
import com.example.data.repository.CodexRepository
import com.example.ui.components.PolicyMeansConvoHub
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.DiscussionViewModel

private const val FORUM_DEEP_LINK = "elforum://forum"

private fun copyForumLink(context: Context, link: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("el.forum Link", link))
}

private fun shareForumContent(context: Context, subject: String, body: String) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, body)
  }
  context.startActivity(Intent.createChooser(sendIntent, "Share Concertated Forum"))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscussionChambersScreen(
  viewModel: DiscussionViewModel,
  isSignedIn: Boolean,
  targetDispatchId: String? = null,
  onTargetDispatchConsumed: () -> Unit = {}
) {
  val context = LocalContext.current
  var linkNotice by remember { mutableStateOf<String?>(null) }

  if (!isSignedIn) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianVoid)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 20.dp)
        .testTag("discussion_chambers_signed_out"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      CloudSignInCard(
        title = "CONCERTATED FORUM",
        description = "Sign in with Google to post and reply across sectors.",
        onAuthSuccess = {}
      )
      PolicyMeansConvoHub(onDiscussTopic = null)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TextButton(
            onClick = {
              copyForumLink(context, FORUM_DEEP_LINK)
              linkNotice = "Copied: $FORUM_DEEP_LINK"
            },
            modifier = Modifier.testTag("copy_forum_link_signed_out")
          ) {
            Icon(
              imageVector = Icons.Default.Link,
              contentDescription = "Copy el.forum link",
              tint = EmpiricalCyan,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("el.forum", color = EmpiricalCyan, fontSize = 12.sp)
          }
          TextButton(
            onClick = {
              shareForumContent(
                context = context,
                subject = "Affect Warrant · el.forum",
                body = "Join the forum on Affect Warrant / el.forum.\n\n$FORUM_DEEP_LINK"
              )
            },
            modifier = Modifier.testTag("share_forum_link_signed_out")
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "Share forum link",
              tint = AmberGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share Forum", color = AmberGold, fontSize = 12.sp)
          }
        }
      if (linkNotice != null) {
        Text(
          text = linkNotice!!,
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 11.sp,
          color = EmpiricalCyan
        )
      }
    }
    return
  }

  val dispatches by viewModel.dispatches.collectAsState()
  val availableWarrants by viewModel.availableWarrants.collectAsState()
  val selectedSector by viewModel.selectedSector.collectAsState()
  val isPosting by viewModel.isPosting.collectAsState()
  val statusMessage by viewModel.statusMessage.collectAsState()
  val currentUid = remember(isSignedIn) { viewModel.currentUserUid() }

  var showComposeSheet by remember { mutableStateOf(false) }
  var isProposalMode by remember { mutableStateOf(false) }
  var composeSector by remember { mutableStateOf(CodexRepository.CONVENTION_SECTORS.first()) }
  var composeTitle by remember { mutableStateOf("") }
  var composeBody by remember { mutableStateOf("") }
  var proposalSource by remember { mutableStateOf("") }
  var proposalFinances by remember { mutableStateOf("") }
  var proposalNotes by remember { mutableStateOf("") }
  var proposalRateCap by remember { mutableFloatStateOf(10f) }
  var composeWarrantRef by remember { mutableStateOf<String?>(null) }

  var activeThreadDispatch by remember { mutableStateOf<ConventionDispatch?>(null) }
  var replyText by remember { mutableStateOf("") }

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val sectors = remember { listOf("All") + CodexRepository.CONVENTION_SECTORS }

  LaunchedEffect(targetDispatchId, dispatches) {
    if (!targetDispatchId.isNullOrBlank()) {
      val matched = dispatches.firstOrNull { it.id == targetDispatchId }
      if (matched != null) {
        activeThreadDispatch = matched
        replyText = ""
        onTargetDispatchConsumed()
      }
    }
  }

  val topLevelDispatches = remember(dispatches, selectedSector) {
    dispatches.filter { d ->
      d.parentDispatchId.isNullOrBlank() &&
        (selectedSector == "All" || d.sector == selectedSector)
    }
  }

  val replyMap = remember(dispatches) {
    dispatches.filter { !it.parentDispatchId.isNullOrBlank() }
      .groupBy { it.parentDispatchId!! }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("discussion_chambers_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "CONCERTATED FORUM",
            fontFamily = CinzelFontFamily,
            fontSize = 17.sp,
            letterSpacing = 1.sp,
            color = AmberGold
          )
          Text(
            text = "Affect Warrant · el.forum",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = MutedSlate
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = {
              copyForumLink(context, FORUM_DEEP_LINK)
              linkNotice = "Copied: $FORUM_DEEP_LINK"
            },
            modifier = Modifier.size(48.dp).testTag("copy_forum_link_button")
          ) {
            Icon(
              imageVector = Icons.Default.Link,
              contentDescription = "Copy el.forum link",
              tint = EmpiricalCyan,
              modifier = Modifier.size(20.dp)
            )
          }
          IconButton(
            onClick = {
              shareForumContent(
                context = context,
                subject = "Affect Warrant · el.forum",
                body = "Join the forum on Affect Warrant / el.forum.\n\n$FORUM_DEEP_LINK"
              )
            },
            modifier = Modifier.size(48.dp).testTag("share_forum_link_button")
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "Share Concertated Forum",
              tint = AmberGold,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // Compact 10+ Means & Global Opinion topic strip inside the underlying Forum
      PolicyMeansConvoHub(
        onDiscussTopic = { item ->
          isProposalMode = item.id == "mean_01"
          composeTitle = "${item.numberLabel}. ${item.title}"
          composeBody = "${item.summary}\n\n${item.globalQuestion}"
          showComposeSheet = true
        },
        modifier = Modifier.padding(bottom = 6.dp)
      )

      // Sector Filter Chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        sectors.forEach { sector ->
          val isSelected = selectedSector == sector
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) AmberGold else BasaltSurface,
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (isSelected) AmberGold else OutlineBorder
            ),
            onClick = { viewModel.selectSector(sector) },
            modifier = Modifier.testTag("sector_chip_${sector.lowercase().replace(" ", "_")}")
          ) {
            Text(
              text = sector,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = if (isSelected) OnAmberGold else AlabasterWhite,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
          }
        }
      }

      val bannerMessage = linkNotice ?: statusMessage
      if (bannerMessage != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = bannerMessage,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              color = EmpiricalCyan,
              modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
              linkNotice = null
              viewModel.clearStatusMessage()
            }) {
              Text("OK", color = AmberGold, fontSize = 11.sp)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (topLevelDispatches.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center
        ) {
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BasaltSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Default.Forum,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(32.dp)
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "NO DISPATCHES IN THIS SECTOR YET",
                fontFamily = CinzelFontFamily,
                fontSize = 14.sp,
                color = AmberGold
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Open the deliberation floor by transmitting a briefing or proposal for Earth-sent delegates.",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 13.sp,
                color = MutedSlate
              )
              Spacer(modifier = Modifier.height(14.dp))
              Button(
                onClick = { showComposeSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(48.dp)
              ) {
                Text("Transmit First Dispatch", fontFamily = SpaceGroteskFontFamily)
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(topLevelDispatches, key = { it.id }) { dispatch ->
            val threadReplies = replyMap[dispatch.id].orEmpty()
            val isOwn = currentUid != null && dispatch.authorUid == currentUid
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = BasaltSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SmokedObsidian,
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.45f))
                  ) {
                    Text(
                      text = dispatch.sector.uppercase(),
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = EmpiricalCyan,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }

                  Text(
                    text = dispatch.authorName,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = MutedSlate
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                  text = dispatch.title,
                  fontFamily = CinzelFontFamily,
                  fontSize = 15.sp,
                  color = AlabasterWhite
                )

                if (!dispatch.warrantRef.isNullOrBlank()) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SmokedObsidian,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AetherViolet.copy(alpha = 0.5f))
                  ) {
                    Text(
                      text = "WARRANT: ${dispatch.warrantRef}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = AetherViolet,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                  text = dispatch.body,
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  color = MutedSlate
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  TextButton(
                    onClick = {
                      activeThreadDispatch = dispatch
                      replyText = ""
                    },
                    modifier = Modifier.testTag("reply_dispatch_${dispatch.id}")
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.Reply,
                      contentDescription = "Open replies",
                      tint = AmberGold,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (threadReplies.isEmpty()) "Respond" else "Thread (${threadReplies.size})",
                      fontFamily = SpaceGroteskFontFamily,
                      fontSize = 12.sp,
                      color = AmberGold
                    )
                  }

                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = {
                        val threadLink = "$FORUM_DEEP_LINK/${dispatch.id}"
                        shareForumContent(
                          context = context,
                          subject = "${dispatch.title} — Concertated Forum",
                          body = "${dispatch.title} (${dispatch.sector})\n\n${dispatch.body.take(500)}\n\nOpen thread: $threadLink"
                        )
                      },
                      modifier = Modifier.size(48.dp).testTag("share_dispatch_${dispatch.id}")
                    ) {
                      Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share dispatch link",
                        tint = EmpiricalCyan,
                        modifier = Modifier.size(17.dp)
                      )
                    }
                    if (isOwn) {
                      IconButton(
                        onClick = { viewModel.deleteDispatch(dispatch.id) },
                        modifier = Modifier.size(48.dp).testTag("delete_dispatch_${dispatch.id}")
                      ) {
                        Icon(
                          imageVector = Icons.Default.Delete,
                          contentDescription = "Delete Dispatch",
                          tint = DimSlate,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                    }
                  }
                }
              }
            }
          }
          item { Spacer(modifier = Modifier.height(72.dp)) }
        }
      }
    }

    // Compose Dispatch FAB
    FloatingActionButton(
      onClick = { showComposeSheet = true },
      containerColor = AmberGold,
      contentColor = OnAmberGold,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(20.dp)
        .testTag("compose_dispatch_fab")
    ) {
      Icon(Icons.Default.Add, contentDescription = "Compose Convention Dispatch")
    }

    // Compose Dispatch Modal Bottom Sheet
    if (showComposeSheet) {
      ModalBottomSheet(
        onDismissRequest = { showComposeSheet = false },
        sheetState = sheetState,
        containerColor = BasaltSurface,
        scrimColor = Color.Black.copy(alpha = 0.7f)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = "TRANSMIT TO FORUM",
            fontFamily = CinzelFontFamily,
            fontSize = 16.sp,
            color = AmberGold
          )

          // Mode toggle: Open Post vs 10% Coordinated Proposal
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (!isProposalMode) AmberGold.copy(alpha = 0.2f) else SmokedObsidian,
              border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (!isProposalMode) AmberGold else OutlineBorder
              ),
              onClick = { isProposalMode = false },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("compose_mode_open")
            ) {
              Text(
                text = "Open Post",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = if (!isProposalMode) AmberGold else MutedSlate,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
              )
            }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isProposalMode) EmpiricalCyan.copy(alpha = 0.18f) else SmokedObsidian,
              border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isProposalMode) EmpiricalCyan else OutlineBorder
              ),
              onClick = {
                isProposalMode = true
                composeSector = "10% Fiscal Pact"
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("compose_mode_proposal")
            ) {
              Text(
                text = "10% Proposal",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = if (isProposalMode) EmpiricalCyan else MutedSlate,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
              )
            }
          }

          if (isProposalMode) {
            OutlinedTextField(
              value = proposalSource,
              onValueChange = { proposalSource = it },
              label = { Text("Suggested source (incurs raise)", fontSize = 12.sp) },
              placeholder = { Text("e.g. corporate margin, luxury levy...", fontSize = 12.sp, color = DimSlate) },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = EmpiricalCyan,
                unfocusedBorderColor = OutlineBorder
              ),
              modifier = Modifier.fillMaxWidth().testTag("proposal_source_input")
            )

            Column {
              Text(
                text = "RAISE CAP (MAX 10%): +${String.format(java.util.Locale.US, "%.1f", proposalRateCap)}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = AmberGold
              )
              Slider(
                value = proposalRateCap.coerceIn(0f, 10f),
                onValueChange = { proposalRateCap = it.coerceIn(0f, 10f) },
                valueRange = 0f..10f,
                steps = 19,
                colors = SliderDefaults.colors(
                  thumbColor = AmberGold,
                  activeTrackColor = AmberGold,
                  inactiveTrackColor = DimSlate
                ),
                modifier = Modifier.fillMaxWidth().testTag("proposal_rate_slider")
              )
            }

            OutlinedTextField(
              value = proposalFinances,
              onValueChange = { proposalFinances = it },
              label = { Text("What the difference finances", fontSize = 12.sp) },
              placeholder = { Text("e.g. transit, power grid, clinics, schools...", fontSize = 12.sp, color = DimSlate) },
              minLines = 2,
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = EmpiricalCyan,
                unfocusedBorderColor = OutlineBorder
              ),
              modifier = Modifier.fillMaxWidth().testTag("proposal_finances_input")
            )

            OutlinedTextField(
              value = proposalNotes,
              onValueChange = { proposalNotes = it },
              label = { Text("Trade-offs or source link (optional)", fontSize = 12.sp) },
              minLines = 2,
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder
              ),
              modifier = Modifier.fillMaxWidth().testTag("proposal_notes_input")
            )
          } else {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              CodexRepository.CONVENTION_SECTORS.forEach { sector ->
                val selected = composeSector == sector
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (selected) AmberGold else SmokedObsidian,
                  border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (selected) AmberGold else OutlineBorder
                  ),
                  onClick = { composeSector = sector }
                ) {
                  Text(
                    text = sector,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = if (selected) OnAmberGold else AlabasterWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  )
                }
              }
            }

            OutlinedTextField(
              value = composeTitle,
              onValueChange = { composeTitle = it },
              label = { Text("Dispatch Subject", fontSize = 12.sp) },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder
              ),
              modifier = Modifier.fillMaxWidth().testTag("dispatch_title_input")
            )

            OutlinedTextField(
              value = composeBody,
              onValueChange = { composeBody = it },
              label = { Text("Briefing or Proposal", fontSize = 12.sp) },
              minLines = 3,
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder
              ),
              modifier = Modifier.fillMaxWidth().testTag("dispatch_body_input")
            )
          }

          if (availableWarrants.isNotEmpty()) {
            Text(
              text = "Link Codex Warrant (optional)",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = MutedSlate
            )
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              availableWarrants.forEach { warrant ->
                val selected = composeWarrantRef == warrant.title
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) AetherViolet else SmokedObsidian,
                  border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (selected) AetherViolet else OutlineBorder
                  ),
                  onClick = {
                    composeWarrantRef = if (selected) null else warrant.title
                  }
                ) {
                  Text(
                    text = warrant.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 11.sp,
                    color = AlabasterWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                  )
                }
              }
            }
          }

          val canSubmit = if (isProposalMode) {
            !isPosting && proposalSource.isNotBlank() && proposalFinances.isNotBlank()
          } else {
            !isPosting && composeTitle.isNotBlank() && composeBody.isNotBlank()
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = { showComposeSheet = false },
              colors = ButtonDefaults.buttonColors(containerColor = SmokedObsidian, contentColor = MutedSlate),
              modifier = Modifier.weight(1f).height(48.dp)
            ) {
              Text("Cancel", fontFamily = SpaceGroteskFontFamily)
            }
            Button(
              onClick = {
                val targetSector = if (isProposalMode) "10% Fiscal Pact" else composeSector
                val rateLabel = String.format(java.util.Locale.US, "%.1f", proposalRateCap.coerceIn(0f, 10f))
                val finalTitle = if (isProposalMode) {
                  "+$rateLabel% Raise · ${proposalSource.trim().take(120)}"
                } else {
                  composeTitle
                }
                val finalBody = if (isProposalMode) {
                  buildString {
                    append("Suggested Source: ${proposalSource.trim()}\n")
                    append("Raise Cap: +$rateLabel% (max 10%, never above)\n")
                    append("Difference Finances: ${proposalFinances.trim()}")
                    if (proposalNotes.isNotBlank()) {
                      append("\n\nNotes / Reference:\n${proposalNotes.trim()}")
                    }
                  }
                } else {
                  composeBody
                }
                viewModel.postDispatch(
                  sector = targetSector,
                  title = finalTitle,
                  body = finalBody,
                  warrantRef = composeWarrantRef
                ) {
                  composeTitle = ""
                  composeBody = ""
                  proposalSource = ""
                  proposalFinances = ""
                  proposalNotes = ""
                  proposalRateCap = 10f
                  composeWarrantRef = null
                  showComposeSheet = false
                }
              },
              enabled = canSubmit,
              colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
              modifier = Modifier.weight(1f).height(48.dp).testTag("submit_dispatch_button")
            ) {
              Text("Post", fontFamily = SpaceGroteskFontFamily)
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }

    // Threaded Replies Bottom Sheet
    if (activeThreadDispatch != null) {
      val parent = activeThreadDispatch!!
      val threadReplies = replyMap[parent.id].orEmpty().sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
      ModalBottomSheet(
        onDismissRequest = { activeThreadDispatch = null },
        sheetState = sheetState,
        containerColor = BasaltSurface,
        scrimColor = Color.Black.copy(alpha = 0.7f)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = parent.title,
                fontFamily = CinzelFontFamily,
                fontSize = 16.sp,
                color = AmberGold
              )
              Text(
                text = "${parent.sector} · ${parent.authorName}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedSlate
              )
            }
            IconButton(
              onClick = {
                val threadLink = "$FORUM_DEEP_LINK/${parent.id}"
                shareForumContent(
                  context = context,
                  subject = "${parent.title} — Concertated Forum",
                  body = "${parent.title} (${parent.sector})\n\n${parent.body.take(500)}\n\nOpen thread: $threadLink"
                )
              },
              modifier = Modifier.size(48.dp).testTag("share_active_thread_button")
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share thread link",
                tint = EmpiricalCyan,
                modifier = Modifier.size(18.dp)
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = parent.body,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 13.sp,
            color = AlabasterWhite
          )

          Spacer(modifier = Modifier.height(14.dp))

          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .height(220.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (threadReplies.isEmpty()) {
              item {
                Text(
                  text = "No delegate responses yet. Add the first reply below.",
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 12.sp,
                  color = DimSlate
                )
              }
            } else {
              items(threadReplies, key = { it.id }) { reply ->
                Card(
                  shape = RoundedCornerShape(8.dp),
                  colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
                  border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                      text = reply.authorName,
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 10.sp,
                      color = EmpiricalCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = reply.body,
                      fontFamily = SpaceGroteskFontFamily,
                      fontSize = 13.sp,
                      color = AlabasterWhite
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = replyText,
              onValueChange = { replyText = it },
              placeholder = { Text("Add delegate response...", fontSize = 12.sp, color = DimSlate) },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder
              ),
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.weight(1f).testTag("thread_reply_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
              onClick = {
                val content = replyText.trim()
                if (content.isNotEmpty()) {
                  viewModel.postDispatch(
                    sector = parent.sector,
                    title = "Re: ${parent.title.take(150)}",
                    body = content,
                    parentDispatchId = parent.id
                  ) {
                    replyText = ""
                  }
                }
              },
              enabled = !isPosting && replyText.isNotBlank(),
              modifier = Modifier.size(48.dp).testTag("submit_reply_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send Reply",
                tint = if (replyText.isNotBlank()) AmberGold else DimSlate
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}
