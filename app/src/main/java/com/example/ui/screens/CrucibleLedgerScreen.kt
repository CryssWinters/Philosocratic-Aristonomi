package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CrucibleFitAllDashboard
import com.example.ui.components.CrucibleForgePane
import com.example.ui.components.CrucibleIntroScene
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.CodexViewModel
import com.example.viewmodel.CrucibleForgeViewModel
import com.example.viewmodel.FaundeskLogEntry
import com.example.viewmodel.FaundeskLogViewModel
import com.example.viewmodel.FaundeskPriority
import com.example.viewmodel.FaundeskStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CrucibleLedgerScreen(
  forgeViewModel: CrucibleForgeViewModel,
  faundeskViewModel: FaundeskLogViewModel,
  codexViewModel: CodexViewModel,
  isSignedIn: Boolean,
  initialTab: Int = 0,
  onOpenCrucibleForging: () -> Unit = {},
  onClose: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onClose)

  // 0: Forge, 1: Faundesk Log, 2: Codex — all contained inside the single CL overlay
  var sectionTab by rememberSaveable { mutableIntStateOf(initialTab) }
  // True = Fit All compact dashboard; False = Fullscreen scrollable Forge / Log / Codex
  var fitAllMode by rememberSaveable { mutableStateOf(initialTab == 0) }
  val logEntries by faundeskViewModel.entries.collectAsState()
  val hasSeenIntroScene by forgeViewModel.hasSeenIntroScene.collectAsState()

  LaunchedEffect(initialTab) {
    sectionTab = initialTab
    if (initialTab != 0) fitAllMode = false
  }

  if (!hasSeenIntroScene && sectionTab == 0) {
    CrucibleIntroScene(
      onBegin = { forgeViewModel.markIntroSceneSeen() },
      modifier = modifier.fillMaxSize()
    )
    return
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("crucible_ledger_screen")
  ) {
    // Single top chrome inside CL: Forge | Log | Codex + Web Forge + Fit All/Fullscreen toggle + Close
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(BasaltSurface)
        .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        listOf(0 to "Forge", 1 to "Log", 2 to "Codex").forEach { (idx, title) ->
          val active = sectionTab == idx && !(idx == 0 && fitAllMode)
          Surface(
            onClick = {
              sectionTab = idx
              if (idx == 0) fitAllMode = false
            },
            shape = RoundedCornerShape(8.dp),
            color = if (active) AmberGold.copy(alpha = 0.18f) else SmokedObsidian,
            border = BorderStroke(1.dp, if (active) AmberGold else OutlineBorder),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("cl_tab_${title.lowercase(Locale.ROOT)}")
          ) {
            Text(
              text = title,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 11.sp,
              fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
              color = if (active) AmberGold else MutedSlate,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = {
            if (sectionTab != 0) {
              sectionTab = 0
              fitAllMode = true
            } else {
              fitAllMode = !fitAllMode
            }
          },
          modifier = Modifier.testTag("cl_toggle_fit_all")
        ) {
          Icon(
            imageVector = if (fitAllMode && sectionTab == 0) Icons.Default.OpenInFull else Icons.Default.GridView,
            contentDescription = if (fitAllMode && sectionTab == 0) "Switch to fullscreen view" else "Switch to fit all view",
            tint = if (fitAllMode && sectionTab == 0) AmberGold else MutedSlate,
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(
          onClick = onOpenCrucibleForging,
          modifier = Modifier.testTag("cl_open_web_forging")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = "Open web forging tool",
            tint = EmpiricalCyan,
            modifier = Modifier.size(17.dp)
          )
        }
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("cl_close_button")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close Crucible Ledger",
            tint = AlabasterWhite,
            modifier = Modifier.size(19.dp)
          )
        }
      }
    }
    HorizontalDivider(color = OutlineBorder, thickness = 1.dp)

    when {
      sectionTab == 0 && fitAllMode -> CrucibleFitAllDashboard(
        forgeViewModel = forgeViewModel,
        logEntryCount = logEntries.size,
        onExpandFullForge = { fitAllMode = false },
        onOpenLog = {
          sectionTab = 1
          fitAllMode = false
        },
        onOpenCodex = {
          sectionTab = 2
          fitAllMode = false
        },
        onOpenWebForging = onOpenCrucibleForging,
        modifier = Modifier.weight(1f)
      )

      sectionTab == 0 -> CrucibleForgePane(
        viewModel = forgeViewModel,
        onLogScarToFaundesk = { scar ->
          faundeskViewModel.addEntry(
            ticketRef = scar.scarCode,
            title = "${scar.alloyName} [${scar.verdict.label}]",
            notes = "${scar.tempBeforeC}°C → ${scar.tempAfterC}°C · ${scar.inscription}",
            status = FaundeskStatus.OPEN,
            priority = if (scar.verdict.name == "FRACTURED") FaundeskPriority.HIGH else FaundeskPriority.NORMAL
          )
          sectionTab = 1
          fitAllMode = false
        },
        modifier = Modifier.weight(1f)
      )

      sectionTab == 1 -> FaundeskLogPane(
        viewModel = faundeskViewModel,
        modifier = Modifier.weight(1f)
      )

      else -> Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        CodexScreen(
          viewModel = codexViewModel,
          isSignedIn = isSignedIn
        )
      }
    }
  }
}

@Composable
private fun FaundeskLogPane(
  viewModel: FaundeskLogViewModel,
  topHeaderContent: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val loggingMode by viewModel.loggingModeEnabled.collectAsState()
  val entries by viewModel.entries.collectAsState()
  val statusFilter by viewModel.statusFilter.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()

  var ticketRef by remember { mutableStateOf("") }
  var title by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var selectedStatus by remember { mutableStateOf(FaundeskStatus.OPEN) }
  var selectedPriority by remember { mutableStateOf(FaundeskPriority.NORMAL) }
  var showForm by remember { mutableStateOf(false) }

  val filteredEntries by remember(entries, statusFilter, searchQuery) {
    derivedStateOf {
      val q = searchQuery.trim().lowercase(Locale.ROOT)
      entries.filter { e ->
        (statusFilter == null || e.status == statusFilter) &&
          (q.isEmpty() ||
            e.ticketRef.lowercase(Locale.ROOT).contains(q) ||
            e.title.lowercase(Locale.ROOT).contains(q) ||
            e.notes.lowercase(Locale.ROOT).contains(q))
      }
    }
  }

  val openCount by remember(entries) {
    derivedStateOf { entries.count { it.status != FaundeskStatus.RESOLVED } }
  }

  val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

  LazyColumn(
    modifier = modifier
      .fillMaxWidth()
      .background(ObsidianVoid),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    if (topHeaderContent != null) {
      item {
        topHeaderContent()
      }
    }

    // Logging Mod header card
    item {
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
        border = BorderStroke(1.dp, OutlineBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "FAUNDESK LOGGING MOD",
                fontFamily = CinzelFontFamily,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                color = AmberGold
              )
              Text(
                text = "$openCount active · ${entries.size} total · local record",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = MutedSlate
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = {
                  val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Crucible — Faundesk Log")
                    putExtra(Intent.EXTRA_TEXT, viewModel.buildExportSummary())
                  }
                  context.startActivity(Intent.createChooser(send, "Share Faundesk Log"))
                },
                modifier = Modifier.testTag("faundesk_share_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Share,
                  contentDescription = "Share Faundesk Log",
                  tint = EmpiricalCyan,
                  modifier = Modifier.size(18.dp)
                )
              }

              Switch(
                checked = loggingMode,
                onCheckedChange = viewModel::setLoggingModeEnabled,
                colors = SwitchDefaults.colors(
                  checkedThumbColor = OnAmberGold,
                  checkedTrackColor = AmberGold,
                  uncheckedThumbColor = MutedSlate,
                  uncheckedTrackColor = SmokedObsidian
                ),
                modifier = Modifier.testTag("faundesk_logging_switch")
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = viewModel::setSearchQuery,
              placeholder = { Text("Filter ref, title, or note…", fontSize = 12.sp, color = MutedSlate) },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("faundesk_search_input")
            )

            Surface(
              onClick = { if (loggingMode) showForm = !showForm },
              shape = RoundedCornerShape(10.dp),
              color = if (loggingMode) AmberGold else SmokedObsidian,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("faundesk_add_toggle")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "New Faundesk entry",
                  tint = if (loggingMode) OnAmberGold else MutedSlate,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (showForm) "Hide" else "Log",
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (loggingMode) OnAmberGold else MutedSlate
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Surface(
              onClick = { viewModel.setStatusFilter(null) },
              shape = RoundedCornerShape(8.dp),
              color = if (statusFilter == null) EmpiricalCyan.copy(alpha = 0.2f) else SmokedObsidian,
              border = BorderStroke(1.dp, if (statusFilter == null) EmpiricalCyan else OutlineBorder),
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Text(
                text = "All",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (statusFilter == null) EmpiricalCyan else MutedSlate,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
            FaundeskStatus.entries.forEach { st ->
              val active = statusFilter == st
              Surface(
                onClick = { viewModel.setStatusFilter(st) },
                shape = RoundedCornerShape(8.dp),
                color = if (active) AmberGold.copy(alpha = 0.2f) else SmokedObsidian,
                border = BorderStroke(1.dp, if (active) AmberGold else OutlineBorder),
                modifier = Modifier.minimumInteractiveComponentSize()
              ) {
                Text(
                  text = st.label,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = if (active) AmberGold else MutedSlate,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
              }
            }
          }
        }
      }
    }

    // Inline composer
    item {
      AnimatedVisibility(visible = loggingMode && showForm) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "RECORD FAUNDESK ITEM",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = AmberGold
            )
            OutlinedTextField(
              value = ticketRef,
              onValueChange = { ticketRef = it },
              label = { Text("Ticket / Ref (optional)", fontSize = 11.sp) },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite
              ),
              modifier = Modifier.fillMaxWidth().testTag("faundesk_ref_input")
            )
            OutlinedTextField(
              value = title,
              onValueChange = { title = it },
              label = { Text("Summary", fontSize = 11.sp) },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite
              ),
              modifier = Modifier.fillMaxWidth().testTag("faundesk_title_input")
            )
            OutlinedTextField(
              value = notes,
              onValueChange = { notes = it },
              label = { Text("Notes / next action", fontSize = 11.sp) },
              minLines = 2,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite
              ),
              modifier = Modifier.fillMaxWidth().testTag("faundesk_notes_input")
            )

            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              FaundeskStatus.entries.forEach { st ->
                val active = selectedStatus == st
                Surface(
                  onClick = { selectedStatus = st },
                  shape = RoundedCornerShape(6.dp),
                  color = if (active) AmberGold.copy(alpha = 0.2f) else BasaltSurface,
                  border = BorderStroke(1.dp, if (active) AmberGold else OutlineBorder),
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Text(
                    text = st.label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (active) AmberGold else MutedSlate,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                  )
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FaundeskPriority.entries.forEach { pr ->
                val active = selectedPriority == pr
                Surface(
                  onClick = { selectedPriority = pr },
                  shape = RoundedCornerShape(6.dp),
                  color = if (active) EmpiricalCyan.copy(alpha = 0.2f) else BasaltSurface,
                  border = BorderStroke(1.dp, if (active) EmpiricalCyan else OutlineBorder),
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Text(
                    text = pr.label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (active) EmpiricalCyan else MutedSlate,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                  )
                }
              }
            }

            Button(
              onClick = {
                if (viewModel.addEntry(ticketRef, title, notes, selectedStatus, selectedPriority)) {
                  ticketRef = ""
                  title = ""
                  notes = ""
                  selectedStatus = FaundeskStatus.OPEN
                  selectedPriority = FaundeskPriority.NORMAL
                  showForm = false
                }
              },
              enabled = title.isNotBlank(),
              colors = ButtonDefaults.buttonColors(
                containerColor = AmberGold,
                contentColor = OnAmberGold
              ),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("faundesk_save_button")
            ) {
              Text("Save Log Entry", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }

    if (filteredEntries.isEmpty()) {
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(BasaltSurface, RoundedCornerShape(10.dp))
            .padding(16.dp)
        ) {
          Text(
            text = if (loggingMode) {
              "No Faundesk entries logged yet. Tap Log to record a ticket, status, and note—all saved locally."
            } else {
              "Logging mode is paused. Flip the switch above to record new Faundesk items."
            },
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate
          )
        }
      }
    } else {
      items(filteredEntries, key = { it.id }) { entry ->
        FaundeskEntryRow(
          entry = entry,
          dateLabel = dateFmt.format(Date(entry.updatedAtMs)),
          onCycleStatus = { viewModel.cycleStatus(entry.id) },
          onDelete = { viewModel.deleteEntry(entry.id) }
        )
      }
    }
  }
}

@Composable
private fun FaundeskEntryRow(
  entry: FaundeskLogEntry,
  dateLabel: String,
  onCycleStatus: () -> Unit,
  onDelete: () -> Unit
) {
  val statusColor = when (entry.status) {
    FaundeskStatus.OPEN -> WarningAmber
    FaundeskStatus.IN_PROGRESS -> EmpiricalCyan
    FaundeskStatus.WAITING -> MutedSlate
    FaundeskStatus.RESOLVED -> SurplusGreen
  }
  val priorityColor = when (entry.priority) {
    FaundeskPriority.HIGH -> DeficitRed
    FaundeskPriority.NORMAL -> MutedSlate
    FaundeskPriority.LOW -> EmpiricalCyan
  }

  Card(
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, OutlineBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("faundesk_entry_${entry.ticketRef}")
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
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
            text = entry.ticketRef,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = AmberGold
          )
          Text(
            text = entry.priority.label.uppercase(Locale.ROOT),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = priorityColor
          )
          Text(
            text = dateLabel,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = MutedSlate
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            onClick = onCycleStatus,
            shape = RoundedCornerShape(6.dp),
            color = statusColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onCycleStatus)
          ) {
            Text(
              text = entry.status.label,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = statusColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }

          IconButton(onClick = onDelete) {
            Icon(
              imageVector = Icons.Default.Delete,
              contentDescription = "Delete entry ${entry.ticketRef}",
              tint = MutedSlate,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = entry.title,
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = AlabasterWhite,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      if (entry.notes.isNotBlank()) {
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = entry.notes,
          fontFamily = SpaceGroteskFontFamily,
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = MutedSlate
        )
      }
    }
  }
}
